package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.client.NarakaRenderPipelines;
import com.yummy.naraka.client.init.DimensionSkyRendererRegistry;
import com.yummy.naraka.client.init.LevelRenderTargetBundleRegistry;
import com.yummy.naraka.client.renderer.*;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements RenderTargetsAccess, KawaseBloomExecutor {
    @Shadow
    private SkyRenderer skyRenderer;

    @Shadow
    @Final
    private LevelRenderState levelRenderState;

    @Shadow
    @Final
    private LevelTargetBundle targets;

    @Shadow
    @Final
    private GameRenderer gameRenderer;

    @Shadow
    @Final
    private static Vector4fc ZERO_CLEAR_COLOR;

    @Unique
    private final NarakaRenderTargets naraka$renderTargets = new NarakaRenderTargets(Minecraft.getInstance());

    @Unique
    private boolean naraka$currentFrameRendersBloom = false;

    @Override
    public NarakaRenderTargets naraka$getRenderTargets() {
        return naraka$renderTargets;
    }

    @Inject(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/LevelTargetBundle;entityOutline:Lcom/mojang/blaze3d/resource/ResourceHandle;", opcode = Opcodes.PUTFIELD))
    private void importNarakaRenderTargets(GraphicsResourceAllocator resourceAllocator, boolean renderOutline, CameraRenderState cameraState, GpuBufferSlice terrainFog, Vector4f fogColor, boolean shouldRenderSky, boolean consistentDepthRequired, CallbackInfo ci, @Local(name = "frame") FrameGraphBuilder frame, @Local(name = "featureFrame") FeatureRenderDispatcher.PreparedFrame featureFrame) {
        for (Identifier id : LevelRenderTargetBundleRegistry.keys())
            targets.replace(id, frame.importExternal(id.getPath(), LevelRenderTargetBundleRegistry.resolve(id, naraka$renderTargets)));
        naraka$currentFrameRendersBloom = NarakaPreparedFrameExtension.naraka$cast(featureFrame).naraka$hasAnyBloom();
    }

    @Inject(method = "lambda$render$0", at = @At("RETURN"))
    private void clearRyoikiMask(Vector4f fogColor, CallbackInfo ci) {
        if (naraka$renderTargets.ryoikiMask.getColorTexture() == null || naraka$renderTargets.ryoikiMask.getDepthTexture() == null)
            return;
        RenderSystem.getDevice()
                .createCommandEncoder()
                .clearColorAndDepthTextures(naraka$renderTargets.ryoikiMask.getColorTexture(), new Vector4f(), naraka$renderTargets.ryoikiMask.getDepthTexture(), 0);
    }

    @Inject(method = "addMainPass", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V"))
    private void readTargets(FrameGraphBuilder frame, FeatureRenderDispatcher.PreparedFrame featureFrame, GpuBufferSlice terrainFog, ChunkSectionsToRender chunkSectionsToRender, boolean consistentDepthRequired, CallbackInfo ci, @Local(name = "pass") FramePass framePass) {
        for (Identifier id : LevelRenderTargetBundleRegistry.keys()) {
            targets.replace(id, framePass.readsAndWrites(targets.getOrThrow(id)));
        }
    }

    /**
     * {@link KawaseBloomExecutor#naraka$tryExecuteKawase(RenderTarget)} must be called after {@link GameRenderer#renderLevel()}
     * for iris, vitrial...
     */
    @Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;executeOutline(Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;)V"))
    private void executeNarakaRenderPass(GpuBufferSlice terrainFog, boolean useImprovedTransparency, ChunkSectionsToRender chunkSectionsToRender, FeatureRenderDispatcher.PreparedFrame featureFrame, boolean hasAlwaysOnTopGizmos, boolean consistentDepthRequired, CallbackInfo ci) {
        NarakaPreparedFrameExtension narakaPreparedFrameExtension = (NarakaPreparedFrameExtension) featureFrame;
        RenderTarget mainTarget = this.targets.main.get();
        naraka$executeRyoikiMask(narakaPreparedFrameExtension, mainTarget);
        if (naraka$currentFrameRendersBloom) {
            naraka$executeBloomMask(narakaPreparedFrameExtension, mainTarget);
        }
    }

    @Unique
    private void naraka$executeRyoikiMask(NarakaPreparedFrameExtension narakaPreparedFrameExtension, RenderTarget mainTarget) {
        Objects.requireNonNull(naraka$renderTargets.ryoikiMask.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Ryoiki Mask", naraka$renderTargets.ryoikiMask.getColorTextureView(), Optional.of(ZERO_CLEAR_COLOR), mainTarget.getDepthTextureView(), OptionalDouble.empty())
        ) {
            RenderSystem.bindDefaultUniforms(renderPass);
            narakaPreparedFrameExtension.naraka$executeRyoikiMask(renderPass);
        }
    }

    @Unique
    private void naraka$executeBloomMask(NarakaPreparedFrameExtension narakaPreparedFrameExtension, RenderTarget mainTarget) {
        Objects.requireNonNull(naraka$renderTargets.bloomMask.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Bloom Mask", naraka$renderTargets.bloomMask.getColorTextureView(), Optional.of(ZERO_CLEAR_COLOR), mainTarget.getDepthTextureView(), OptionalDouble.empty())
        ) {
            RenderSystem.bindDefaultUniforms(renderPass);
            narakaPreparedFrameExtension.naraka$executeBloomMask(renderPass);
        }
    }

    @Override
    public void naraka$tryExecuteKawase(RenderTarget mainTarget) {
        if (!naraka$currentFrameRendersBloom)
            return;

        naraka$drawKawase("Bloom Mask", naraka$renderTargets.bloomMask, naraka$renderTargets.kawase[1], NarakaRenderPipelines.KAWASE_UP);
        for (int index = 1; index < naraka$renderTargets.kawase.length - 1; index++)
            naraka$drawKawase("Kawase Down", naraka$renderTargets.kawase[index], naraka$renderTargets.kawase[index + 1], NarakaRenderPipelines.KAWASE_DOWN);
        for (int index = naraka$renderTargets.kawase.length - 1; index > 0; index--)
            naraka$drawKawase("Kawase Up", naraka$renderTargets.kawase[index], naraka$renderTargets.kawase[index - 1], NarakaRenderPipelines.KAWASE_UP);
        naraka$drawBloomComposite(mainTarget);
    }

    @Unique
    private void naraka$drawKawase(String name, RenderTarget input, RenderTarget output, RenderPipeline pipeline) {
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(output.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> name, output.getColorTextureView(), Optional.of(ZERO_CLEAR_COLOR), null, OptionalDouble.empty())
        ) {
            renderPass.setUniform("InSampler", input.getColorTextureView(), sampler);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
            renderPass.draw(3, 1, 0, 0);
        }
    }

    @Unique
    private void naraka$drawBloomComposite(RenderTarget mainTarget) {
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(mainTarget.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Bloom Composite", mainTarget.getColorTextureView(), Optional.empty(), mainTarget.getDepthTextureView(), OptionalDouble.empty())
        ) {
            renderPass.setUniform("MaskSampler", naraka$renderTargets.bloomMask.getColorTextureView(), sampler);
            renderPass.setUniform("BloomSampler", naraka$renderTargets.kawase[0].getColorTextureView(), sampler);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(NarakaRenderPipelines.BLOOM_COMPOSITE));
            renderPass.draw(3, 1, 0, 0);
        }
    }

    @Inject(
            method = "addSkyPass",
            at = @At("RETURN")
    )
    private void renderDimensionSky(FrameGraphBuilder frame, CameraRenderState cameraState, GpuBufferSlice skyFog, CallbackInfo ci) {
        if (levelRenderState.skyRenderState instanceof DimensionTypeProvider dimensionTypeProvider) {
            FramePass framePass = frame.addPass("custom dimension sky");
            targets.main = framePass.readsAndWrites(targets.main);
            framePass.executes(() -> {
                DimensionSkyRendererRegistry.get(dimensionTypeProvider.naraka$getDimensionType())
                        .renderSky(levelRenderState, targets, frame, cameraState, skyFog, skyRenderer);
            });
        }
    }

    @ModifyArg(
            method = "addSkyPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V")
    )
    public Runnable replaceHerobrineSkyPass(Runnable original,
                                            @Local(argsOnly = true, name = "skyFog") GpuBufferSlice skyFog) {
        if (levelRenderState.skyRenderState.skybox == DimensionType.Skybox.OVERWORLD && naraka$isHerobrineSkyEnabled())
            return () -> HerobrineSkyRenderHelper.renderHerobrineSky(gameRenderer.mainRenderTarget(), skyRenderer, skyFog);
        return original;
    }

    @ModifyArgs(
            method = "prepareTranslucents",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CloudRenderer;prepare(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V")
    )
    public void speedUpClouds(Args args) {
        long gameTime = args.get(5);
        float partialTicks = args.get(6);
        if (naraka$isHerobrineSkyEnabled()) {
            int speed = NarakaConfig.CLIENT.herobrineSkyCloudSpeed.getValue();
            args.set(5, gameTime * speed);
            args.set(6, partialTicks * speed);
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

    @Unique
    private static boolean naraka$isHerobrineSkyEnabled() {
        return NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue() && !NarakaClientContext.SHADER_ENABLED.getValue();
    }
}
