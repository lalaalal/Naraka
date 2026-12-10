package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.client.NarakaRenderPipelines;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.init.DimensionSkyRendererRegistry;
import com.yummy.naraka.client.init.LevelRenderTargetBundleRegistry;
import com.yummy.naraka.client.renderer.*;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import com.yummy.naraka.client.util.IrisCompat;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.dimension.DimensionType;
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
public abstract class LevelRendererMixin implements RenderTargetsAccess, NarakaRenderTargetExecutor {
    @Shadow
    private SkyRenderer skyRenderer;

    @Shadow
    @Final
    private LevelRenderState levelRenderState;

    @Shadow
    @Final
    private LevelTargetBundle targets;

    @Unique
    private final NarakaRenderTargets naraka$renderTargets = new NarakaRenderTargets(Minecraft.getInstance());

    @Unique
    private boolean naraka$currentFrameRendersBloom = false;

    @Override
    public NarakaRenderTargets naraka$getRenderTargets() {
        return naraka$renderTargets;
    }

    @Inject(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/LevelTargetBundle;entityOutline:Lcom/mojang/blaze3d/resource/ResourceHandle;", opcode = Opcodes.PUTFIELD))
    private void importNarakaRenderTargets(GraphicsResourceAllocator resourceAllocator, boolean renderOutline, CameraRenderState cameraState, GpuBufferSlice fogBuffer, boolean consistentDepthRequired, CallbackInfo ci, @Local(name = "frame") FrameGraphBuilder frame, @Local(name = "featureFrame") FeatureRenderDispatcher.PreparedFrame featureFrame) {
        for (Identifier id : LevelRenderTargetBundleRegistry.keys())
            targets.replace(id, frame.importExternal(id.getPath(), LevelRenderTargetBundleRegistry.resolve(id, naraka$renderTargets)));
        naraka$currentFrameRendersBloom = NarakaPreparedFrameExtension.naraka$cast(featureFrame).naraka$hasAnyBloom();
        Objects.requireNonNull(naraka$renderTargets.longinus.getColorTexture());
        RenderSystem.getDevice().createCommandEncoder()
                .clearColorTexture(naraka$renderTargets.longinus.getColorTexture(), LevelRenderer.ZERO_CLEAR_COLOR);
    }

    @Inject(method = "addMainPass", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V"))
    private void readTargets(FrameGraphBuilder frame, FeatureRenderDispatcher.PreparedFrame featureFrame, GpuBufferSlice fogBuffer, ChunkSectionsToRender chunkSectionsToRender, boolean consistentDepthRequired, CallbackInfo ci, @Local(name = "pass") FramePass framePass) {
        for (Identifier id : LevelRenderTargetBundleRegistry.keys()) {
            targets.replace(id, framePass.readsAndWrites(targets.getOrThrow(id)));
        }
    }

    @Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;executeOutline(Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;)V"))
    private void executeNarakaRenderPass(GpuBufferSlice fogBuffer, FeatureRenderDispatcher.PreparedFrame featureFrame, boolean useImprovedTransparency, ChunkSectionsToRender chunkSectionsToRender, boolean hasAlwaysOnTopGizmos, boolean consistentDepthRequired, CallbackInfo ci) {
        NarakaPreparedFrameExtension narakaPreparedFrameExtension = NarakaPreparedFrameExtension.naraka$cast(featureFrame);
        RenderTarget mainTarget = this.targets.main.get();
        NarakaRenderUtils.executeNarakaPhase("Ryoiki Mask", narakaPreparedFrameExtension, mainTarget, naraka$renderTargets.ryoikiMask, RenderTypeGroup.RYOIKI_MASK);
        NarakaRenderUtils.executeNarakaPhase("Longinus", narakaPreparedFrameExtension, mainTarget, naraka$renderTargets.longinus, RenderTypeGroup.LONGINUS, Optional.empty());
        if (naraka$currentFrameRendersBloom) {
            naraka$executeBloomMask(narakaPreparedFrameExtension, mainTarget);
        }
    }

    @Unique
    private void naraka$executeBloomMask(NarakaPreparedFrameExtension narakaPreparedFrameExtension, RenderTarget mainTarget) {
        NarakaRenderUtils.executeNarakaPhase("Bloom Mask", narakaPreparedFrameExtension, mainTarget, naraka$renderTargets.bloomMask, RenderTypeGroup.BLOOM_MASK);

        naraka$drawKawase("Bloom Mask", naraka$renderTargets.bloomMask, naraka$renderTargets.kawase[1], NarakaRenderPipelines.KAWASE_DOWN);
        for (int index = 1; index < naraka$renderTargets.kawase.length - 1; index++)
            naraka$drawKawase("Kawase Down", naraka$renderTargets.kawase[index], naraka$renderTargets.kawase[index + 1], NarakaRenderPipelines.KAWASE_DOWN);
        for (int index = naraka$renderTargets.kawase.length - 1; index > 0; index--)
            naraka$drawKawase("Kawase Up", naraka$renderTargets.kawase[index], naraka$renderTargets.kawase[index - 1], NarakaRenderPipelines.KAWASE_UP);
    }

    @Override
    public void naraka$tryExecuteBloomComposite(RenderTarget mainTarget) {
        if (!naraka$currentFrameRendersBloom)
            return;

        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(mainTarget.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Bloom Composite", RenderPassLayouts.COLOR_ONLY, mainTarget.getColorTextureView())
        ) {
            renderPass.setUniform("MaskSampler", naraka$renderTargets.bloomMask.getColorTextureView(), sampler);
            renderPass.setUniform("BloomSampler", naraka$renderTargets.kawase[0].getColorTextureView(), sampler);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(NarakaRenderPipelines.BLOOM_COMPOSITE, renderPass.activeSubpass()));
            renderPass.draw(3, 1, 0, 0);
        }
    }

    @Override
    public void naraka$tryExecuteLonginus(RenderTarget mainTarget) {
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(mainTarget.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Longinus", RenderPassLayouts.COLOR_ONLY, mainTarget.getColorTextureView())
        ) {
            renderPass.setUniform("InSampler", naraka$renderTargets.longinus.getColorTextureView(), sampler);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(NarakaRenderPipelines.BLIT_LONGINUS, renderPass.activeSubpass()));
            renderPass.draw(3, 1, 0, 0);
        }
    }

    @Unique
    private void naraka$drawKawase(String name, RenderTarget input, RenderTarget output, RenderPipeline pipeline) {
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(output.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> name, RenderPassLayouts.COLOR_ONLY, output.getColorTextureView(), Optional.of(LevelRenderer.ZERO_CLEAR_COLOR), null, OptionalDouble.empty())
        ) {
            renderPass.setUniform("InSampler", input.getColorTextureView(), sampler);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, renderPass.activeSubpass()));
            renderPass.draw(3, 1, 0, 0);
        }
    }

    @Inject(
            method = "addSkyPass",
            at = @At("RETURN")
    )
    private void renderDimensionSky(FrameGraphBuilder frame, GpuBufferSlice fogBuffer, CallbackInfo ci) {
        if (levelRenderState.skyRenderState instanceof DimensionTypeProvider dimensionTypeProvider) {
            FramePass framePass = frame.addPass("custom dimension sky");
            targets.main = framePass.readsAndWrites(targets.main);
            framePass.executes(() -> {
                DimensionSkyRendererRegistry.get(dimensionTypeProvider.naraka$getDimensionType())
                        .renderSky(levelRenderState, targets, frame, fogBuffer, skyRenderer);
            });
        }
    }

    @ModifyArg(
            method = "addSkyPass",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V")
    )
    public Runnable replaceHerobrineSkyPass(Runnable original, @Local(argsOnly = true, name = "fogBuffer") GpuBufferSlice fogBuffer) {
        if (levelRenderState.skyRenderState.skybox == DimensionType.Skybox.OVERWORLD && naraka$isHerobrineSkyEnabled())
            return () -> HerobrineSkyRenderHelper.renderHerobrineSky(this.targets.sky.get(), skyRenderer, this.levelRenderState.skyRenderState, fogBuffer, this.levelRenderState.cameraRenderState.fogData.color);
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
        return NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue() && !IrisCompat.isShaderPackInUse();
    }
}
