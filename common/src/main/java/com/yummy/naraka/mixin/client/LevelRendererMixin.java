package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.client.NarakaRenderPipelines;
import com.yummy.naraka.client.init.DimensionSkyRendererRegistry;
import com.yummy.naraka.client.init.LevelRenderTargetBundleRegistry;
import com.yummy.naraka.client.renderer.*;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalInt;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements RenderTargetsAccess {
    @Shadow
    private SkyRenderer skyRenderer;

    @Shadow
    @Final
    private CloudRenderer cloudRenderer;

    @Shadow
    @Final
    private LevelRenderState levelRenderState;

    @Shadow
    @Final
    private LevelTargetBundle targets;

    @Shadow
    private @Nullable ClientLevel level;

    @Shadow
    @Final
    private Minecraft minecraft;
    @Unique
    private final NarakaRenderTargets naraka$renderTargets = new NarakaRenderTargets(Minecraft.getInstance());

    @Unique
    private static boolean naraka$isHerobrineSkyEnabled() {
        return NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue() && !NarakaClientContext.SHADER_ENABLED.getValue();
    }

    @Override
    public NarakaRenderTargets naraka$getRenderTargets() {
        return naraka$renderTargets;
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;addPass(Ljava/lang/String;)Lcom/mojang/blaze3d/framegraph/FramePass;"))
    private void importNarakaRenderTargets(GraphicsResourceAllocator resourceAllocator, DeltaTracker deltaTracker, boolean renderOutline, CameraRenderState cameraState, Matrix4fc modelViewMatrix, GpuBufferSlice terrainFog, Vector4f fogColor, boolean shouldRenderSky, ChunkSectionsToRender chunkSectionsToRender, CallbackInfo ci, @Local(name = "frame") FrameGraphBuilder frame) {
        for (Identifier id : LevelRenderTargetBundleRegistry.keys())
            targets.replace(id, frame.importExternal(id.getPath(), LevelRenderTargetBundleRegistry.resolve(id, naraka$renderTargets)));
    }

    @Inject(method = "lambda$renderLevel$0", at = @At("RETURN"))
    private void clearRyoikiMask(Vector4f fogColor, CallbackInfo ci) {
        Objects.requireNonNull(naraka$renderTargets.ryoikiMask.getColorTexture());
        Objects.requireNonNull(naraka$renderTargets.ryoikiMask.getDepthTexture());
        RenderSystem.getDevice()
                .createCommandEncoder()
                .clearColorAndDepthTextures(naraka$renderTargets.ryoikiMask.getColorTexture(), 0, naraka$renderTargets.ryoikiMask.getDepthTexture(), 0);

        Objects.requireNonNull(naraka$renderTargets.bloomMask.getColorTexture());
        RenderSystem.getDevice()
                .createCommandEncoder()
                .clearColorTexture(naraka$renderTargets.bloomMask.getColorTexture(), 0);
    }

    @Inject(method = "addMainPass", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V"))
    private void readTargets(FrameGraphBuilder frame, Frustum frustum, Matrix4fc modelViewMatrix, GpuBufferSlice terrainFog, boolean renderOutline, LevelRenderState levelRenderState, DeltaTracker deltaTracker, ProfilerFiller profiler, ChunkSectionsToRender chunkSectionsToRender, CallbackInfo ci, @Local(name = "pass") FramePass framePass) {
        for (Identifier id : LevelRenderTargetBundleRegistry.keys()) {
            targets.replace(id, framePass.readsAndWrites(targets.getOrThrow(id)));
        }
    }

    /**
     * To use gameTime in {@link GameRendererMixin#extractPostEffectUniform(DeltaTracker, boolean, CallbackInfo)}
     */
    @Inject(method = "extractLevel", at = @At("RETURN"))
    private void storeGameTime(DeltaTracker deltaTracker, Camera camera, float deltaPartialTick, CallbackInfo ci) {
        if (level != null)
            levelRenderState.gameTime = level.getGameTime();
    }

    @Inject(method = "addSkyPass", at = @At("RETURN"))
    private void renderDimensionSky(FrameGraphBuilder frame, CameraRenderState cameraState, GpuBufferSlice skyFog, CallbackInfo ci) {
        if (levelRenderState.skyRenderState instanceof DimensionTypeProvider dimensionTypeProvider) {
            DimensionSkyRendererRegistry.get(dimensionTypeProvider.naraka$getDimensionType())
                    .renderSky(levelRenderState, targets, frame, cameraState, skyFog, skyRenderer);
        }
    }

    @SuppressWarnings("UnresolvedMixinReference")
    @ModifyArg(
            method = {"addSkyPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", "addSkyPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Matrix4fc;)V"},
            require = 1,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V")
    )
    public Runnable replaceHerobrineSkyPass(Runnable original,
                                            @Local(argsOnly = true, name = "skyFog") GpuBufferSlice skyFog,
                                            @Local(name = "state") SkyRenderState state) {
        if (state.skybox == DimensionType.Skybox.OVERWORLD && naraka$isHerobrineSkyEnabled())
            return () -> HerobrineSkyRenderHelper.renderHerobrineSky(skyRenderer, skyFog);
        return original;
    }

    @SuppressWarnings("UnresolvedMixinReference")
    @ModifyArg(
            method = {"addCloudsPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/CloudStatus;Lnet/minecraft/world/phys/Vec3;JFIFI)V", "addCloudsPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/CloudStatus;Lnet/minecraft/world/phys/Vec3;JFIFILorg/joml/Matrix4fc;)V"},
            require = 1,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V")
    )
    public Runnable speedUpClouds(Runnable original,
                                  @Local(argsOnly = true, name = "cloudStatus") CloudStatus cloudStatus,
                                  @Local(argsOnly = true, name = "cameraPosition") Vec3 cameraPosition,
                                  @Local(argsOnly = true, name = "partialTicks") float partialTicks,
                                  @Local(argsOnly = true, name = "cloudHeight") float cloudHeight,
                                  @Local(argsOnly = true, name = "cloudRange") int cloudRange,
                                  @Local(argsOnly = true, name = "gameTime") long gameTime) {
        if (naraka$isHerobrineSkyEnabled()) {
            int speed = NarakaConfig.CLIENT.herobrineSkyCloudSpeed.getValue();
            return () -> this.cloudRenderer.render(ARGB.white(0.8f), cloudStatus, cloudHeight, cloudRange, cameraPosition, gameTime * speed, partialTicks * speed);
        }
        return original;
    }

    @Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBuffers;outlineBufferSource()Lnet/minecraft/client/renderer/OutlineBufferSource;"))
    private void executeNaraka(GpuBufferSlice terrainFog, LevelRenderState levelRenderState, ProfilerFiller profiler, ChunkSectionsToRender chunkSectionsToRender, ResourceHandle<RenderTarget> entityOutlineTarget, ResourceHandle<RenderTarget> translucentTarget, ResourceHandle<RenderTarget> mainTarget, ResourceHandle<RenderTarget> itemEntityTarget, ResourceHandle<RenderTarget> particleTarget, boolean renderOutline, Matrix4fc modelViewMatrix, CallbackInfo ci) {
        RenderSystem.outputDepthTextureOverride = minecraft.getMainRenderTarget().getDepthTextureView();
        NarakaRenderBuffers.naraka$get().naraka$getBloomMask().endBatch();
        NarakaRenderBuffers.naraka$get().naraka$getRyoikiMask().endBatch();
        RenderSystem.outputDepthTextureOverride = null;

        naraka$executeBloomMask();
        naraka$executeKawase(minecraft.getMainRenderTarget());
    }

    @Unique
    private void naraka$executeBloomMask() {
        naraka$drawKawase("Bloom Mask", naraka$renderTargets.bloomMask, naraka$renderTargets.kawase[1], NarakaRenderPipelines.KAWASE_DOWN);
        for (int index = 1; index < naraka$renderTargets.kawase.length - 1; index++)
            naraka$drawKawase("Kawase Down", naraka$renderTargets.kawase[index], naraka$renderTargets.kawase[index + 1], NarakaRenderPipelines.KAWASE_DOWN);
        for (int index = naraka$renderTargets.kawase.length - 1; index > 0; index--)
            naraka$drawKawase("Kawase Up", naraka$renderTargets.kawase[index], naraka$renderTargets.kawase[index - 1], NarakaRenderPipelines.KAWASE_UP);
    }

    @Unique
    private void naraka$executeKawase(RenderTarget mainTarget) {
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(mainTarget.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Bloom Composite", mainTarget.getColorTextureView(), OptionalInt.empty(), null, OptionalDouble.empty())
        ) {
            renderPass.bindTexture("MaskSampler", naraka$renderTargets.bloomMask.getColorTextureView(), sampler);
            renderPass.bindTexture("BloomSampler", naraka$renderTargets.kawase[0].getColorTextureView(), sampler);
            renderPass.setPipeline(NarakaRenderPipelines.BLOOM_COMPOSITE);
            renderPass.draw(0, 3);
        }
    }

    @Unique
    private void naraka$drawKawase(String name, RenderTarget input, RenderTarget output, RenderPipeline pipeline) {
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(output.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> name, output.getColorTextureView(), OptionalInt.of(0), null, OptionalDouble.empty())
        ) {
            renderPass.bindTexture("InSampler", input.getColorTextureView(), sampler);
            renderPass.setPipeline(pipeline);
            renderPass.draw(0, 3);
        }
    }

    @Inject(method = "resize", at = @At("RETURN"))
    private void resize(int width, int height, CallbackInfo ci) {
        naraka$renderTargets.resize(width, height);
    }

    @Inject(method = "close", at = @At("RETURN"))
    private void onClose(CallbackInfo ci) {
        DimensionSkyRendererRegistry.close();
        naraka$renderTargets.destroyBuffers();
    }
}
