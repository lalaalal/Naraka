package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.client.init.DimensionSkyRendererRegistry;
import com.yummy.naraka.client.init.LevelRenderTargetBundleRegistry;
import com.yummy.naraka.client.renderer.*;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import com.yummy.naraka.client.util.IrisCompat;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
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

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements NarakaRenderComponentAccess {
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
    private final BloomRenderer naraka$bloomRenderer = new BloomRenderer(naraka$renderTargets);

    @Unique
    private final LonginusRenderer naraka$longinusRenderer = new LonginusRenderer(naraka$renderTargets);

    @Unique
    private final RyoikiMaskRenderer naraka$ryoikiMaskRenderer = new RyoikiMaskRenderer(naraka$renderTargets);

    @Override
    public NarakaRenderTargets naraka$getRenderTargets() {
        return naraka$renderTargets;
    }

    @Override
    public BloomRenderer naraka$getBloomRenderer() {
        return naraka$bloomRenderer;
    }

    @Override
    public LonginusRenderer naraka$getLonginusRenderer() {
        return naraka$longinusRenderer;
    }

    @Override
    public RyoikiMaskRenderer naraka$getRyoikiMaskRenderer() {
        return naraka$ryoikiMaskRenderer;
    }

    @Inject(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/LevelTargetBundle;entityOutline:Lcom/mojang/blaze3d/resource/ResourceHandle;", opcode = Opcodes.PUTFIELD))
    private void importNarakaRenderTargets(GraphicsResourceAllocator resourceAllocator, boolean renderOutline, CameraRenderState cameraState, GpuBufferSlice fogBuffer, boolean consistentDepthRequired, CallbackInfo ci, @Local(name = "frame") FrameGraphBuilder frame, @Local(name = "featureFrame") FeatureRenderDispatcher.PreparedFrame featureFrame) {
        for (Identifier id : LevelRenderTargetBundleRegistry.keys())
            targets.replace(id, frame.importExternal(id.getPath(), LevelRenderTargetBundleRegistry.resolve(id, naraka$renderTargets)));
        naraka$bloomRenderer.updateBloomState(NarakaPreparedFrameExtension.naraka$cast(featureFrame).naraka$hasAnyBloom());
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
        naraka$ryoikiMaskRenderer.executeRyoikiMask(narakaPreparedFrameExtension, mainTarget);
        naraka$longinusRenderer.executeLonginus(narakaPreparedFrameExtension, mainTarget);
        naraka$bloomRenderer.executeBloomMask(narakaPreparedFrameExtension, mainTarget);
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
