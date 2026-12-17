package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.client.NarakaTextures;
import com.yummy.naraka.client.init.DimensionSkyRendererRegistry;
import com.yummy.naraka.client.renderer.*;
import com.yummy.naraka.world.entity.data.EntityDataHelper;
import com.yummy.naraka.world.entity.data.NarakaEntityDataTypes;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements NarakaRenderComponentAccess {
    @Shadow
    private @Nullable ClientLevel level;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private final NarakaRenderTargets naraka$renderTargets = new NarakaRenderTargets(Minecraft.getInstance());

    @Unique
    private final BloomRenderer naraka$bloomRenderer = new BloomRenderer(naraka$renderTargets);

    @Unique
    private final RyoikiMaskRenderer naraka$ryoikiMaskRenderer = new RyoikiMaskRenderer(naraka$renderTargets);

    @Override
    public BloomRenderer naraka$getBloomRenderer() {
        return naraka$bloomRenderer;
    }

    @Override
    public RyoikiMaskRenderer naraka$getRyoikiMaskRenderer() {
        return naraka$ryoikiMaskRenderer;
    }

    @Override
    public NarakaRenderTargets naraka$getRenderTargets() {
        return naraka$renderTargets;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void prepareDimensionSkyRenderers(Minecraft minecraft, EntityRenderDispatcher entityRenderDispatcher, BlockEntityRenderDispatcher blockEntityRenderDispatcher, RenderBuffers renderBuffers, CallbackInfo ci) {
        DimensionSkyRendererRegistry.setup();
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void tick(CallbackInfo ci) {
        if (NarakaClientContext.TICK_FROZEN.getValue())
            ci.cancel();
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;getRenderDistance()F"))
    private void clearAndCopyDepth(PoseStack poseStack, float partialTick, long finishNanoTime, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f projectionMatrix, CallbackInfo ci) {
        naraka$renderTargets.clear();
    }

    @Inject(
            method = "renderLevel",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"),
            slice = @Slice(
                    from = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;waterMask()Lnet/minecraft/client/renderer/RenderType;"),
                    to = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPoseMatrix(Lorg/joml/Matrix4f;)V")
            )
    )
    private void endBatches(PoseStack poseStack, float partialTick, long finishNanoTime, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f projectionMatrix, CallbackInfo ci) {
        RenderTarget mainTarget = minecraft.getMainRenderTarget();
        naraka$ryoikiMaskRenderer.executeRyoikiMask(mainTarget);
        naraka$bloomRenderer.executeBloomMask(mainTarget);
        mainTarget.bindWrite(false);
    }

    @ModifyArg(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderClouds(Lcom/mojang/blaze3d/vertex/PoseStack;Lorg/joml/Matrix4f;FDDD)V"))
    private float fixCloudPartialTickOnTickFreeze(float partialTicks) {
        if (NarakaClientContext.TICK_FROZEN.getValue())
            return NarakaClientContext.FROZEN_PARTIAL_TICK.getValue();
        return partialTicks;
    }

    @ModifyArg(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderEntity(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"))
    private float fixEntityPartialTickOnTickFreeze(float partialTicks, @Local Entity entity) {
        if (NarakaClientContext.TICK_FROZEN.getValue() && !EntityDataHelper.getRawEntityData(entity, NarakaEntityDataTypes.KEEP_UNFROZEN.getConcreteValue()))
            return NarakaClientContext.FROZEN_PARTIAL_TICK.getValue();
        return partialTicks;
    }

    @ModifyExpressionValue(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getMoonPhase()I"))
    private int modifyMoonPhase(int original) {
        if (naraka$isHerobrineSkyEnabled())
            return 4;
        return original;
    }

    @ModifyExpressionValue(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getStarBrightness(F)F"))
    private float modifyStarBrightness(float original) {
        if (naraka$isHerobrineSkyEnabled())
            return 0;
        return original;
    }

    @Inject(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getStarBrightness(F)F"))
    private void renderEclipse(PoseStack poseStack, Matrix4f projectionMatrix, float partialTick, Camera camera, boolean isFoggy, Runnable skyFogSetup, CallbackInfo ci) {
        if (naraka$isHerobrineSkyEnabled()) {
            NarakaSkyRenderer.renderEclipse(poseStack, Tesselator.getInstance(), NarakaTextures.ECLIPSE);
        }
    }

    @Inject(method = "renderSky", at = @At("RETURN"))
    private void renderDimensionSky(PoseStack poseStack, Matrix4f projectionMatrix, float partialTick, Camera camera, boolean isFoggy, Runnable skyFogSetup, CallbackInfo ci) {
        if (level == null)
            return;
        DimensionSkyRendererRegistry.get(level.dimension())
                .renderSky(poseStack, level, projectionMatrix, partialTick, camera, isFoggy, skyFogSetup);
    }

    @Inject(method = "resize", at = @At("RETURN"))
    private void onResize(int width, int height, CallbackInfo ci) {
        naraka$renderTargets.resize(width, height);
    }

    @Inject(method = "close", at = @At("RETURN"))
    private void onClose(CallbackInfo ci) {
        naraka$renderTargets.destroyBuffers();
    }

    @Unique
    private static boolean naraka$isHerobrineSkyEnabled() {
        return NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue();
    }
}
