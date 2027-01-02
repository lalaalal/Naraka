package com.yummy.naraka.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.renderer.entity.state.ShinyEffectRenderState;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.util.interpolation.Interpolation;
import com.yummy.naraka.world.entity.ShinyEffect;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;

public class ShinyEffectRenderer extends EntityRenderer<ShinyEffect, ShinyEffectRenderState> {
    public ShinyEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ShinyEffectRenderState createRenderState() {
        return new ShinyEffectRenderState();
    }

    @Override
    public void extractRenderState(ShinyEffect entity, ShinyEffectRenderState reusedState, float partialTick) {
        super.extractRenderState(entity, reusedState, partialTick);
        reusedState.isVertical = entity.isVertical();
        reusedState.scale = entity.getScale();
        reusedState.lifetime = entity.getLifetime();
        reusedState.color = entity.getColor();
        reusedState.rotation = entity.getRotation();
        reusedState.ryoikiMask = entity.isRyoikiMask();
    }

    @Override
    public boolean shouldRender(ShinyEffect livingEntity, Frustum camera, double camX, double camY, double camZ, float partialTicks) {
        return true;
    }

    @Override
    protected boolean affectedByCulling(ShinyEffect display) {
        return false;
    }

    public static void submitShiny(float tick, int lifetime, float scale, boolean isVertical, int color, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        submitShiny(tick, lifetime, scale, isVertical, color, poseStack, submitNodeCollector, cameraRenderState, RenderTypes.lightning());
    }

    public static void submitShiny(float tick, int lifetime, float scale, boolean isVertical, int color, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, RenderType renderType) {
        submitShiny(tick, lifetime, scale, cameraRenderState.yRot + 180, isVertical, color, poseStack, submitNodeCollector, renderType);
    }

    public static void submitShiny(float tick, int lifetime, float scale, float yRot, boolean isVertical, int color, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        submitShiny(tick, lifetime, scale, yRot, isVertical, color, poseStack, submitNodeCollector, RenderTypes.lightning());
    }

    public static void submitShiny(float tick, int lifetime, float scale, float yRot, boolean isVertical, int color, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, RenderType renderType) {
        if (tick < 0 || tick > lifetime)
            return;

        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        poseStack.rotate(Axis.YN.rotationDegrees(yRot));
        if (isVertical)
            poseStack.rotate(Axis.ZN.rotationDegrees(90));
        submitShiny(tick, lifetime, color, poseStack, submitNodeCollector, renderType);

        poseStack.rotate(Axis.ZN.rotationDegrees(90));
        poseStack.scale(0.5f, 0.5f, 0.5f);
        submitShiny(tick, lifetime, color, poseStack, submitNodeCollector, renderType);
        poseStack.popPose();
    }

    private static void submitShiny(float tick, int lifetime, int color, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, RenderType renderType) {
        poseStack.pushPose();
        float width = Interpolation.FLOAT_EASE_OUT.apply(tick / lifetime, 0, 20);
        float height = Interpolation.FLOAT_EASE_IN.apply(tick / lifetime, 0.1f, 0);

        submitNodeCollector.order(1).submitCustomGeometry(poseStack, NarakaRenderTypes.bloomMask(), renderRhombus(width * 0.75f, height * 5f, 0x88, color));
        submitNodeCollector.order(0).submitCustomGeometry(poseStack, renderType, renderRhombus(width, height, 0xff, 0xffffff));

        poseStack.popPose();
    }

    private static SubmitNodeCollector.CustomGeometryRenderer renderRhombus(final float width, final float height, final int alpha, final int color) {
        return (pose, vertexConsumer) -> NarakaRenderUtils.renderRhombus(pose, vertexConsumer, width, height, LightCoordsUtil.FULL_BRIGHT, alpha, color);
    }

    private RenderType getRenderType(ShinyEffectRenderState renderState) {
        if (renderState.ryoikiMask)
            return NarakaRenderTypes.ryoikiMask();
        return RenderTypes.lightning();
    }

    @Override
    public void submit(ShinyEffectRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        poseStack.rotate(Axis.ZP.rotationDegrees(renderState.rotation));
        RenderType renderType = getRenderType(renderState);
        submitShiny(renderState.ageInTicks, renderState.lifetime, renderState.scale, renderState.isVertical, renderState.color, poseStack, nodeCollector, cameraRenderState, renderType);
        poseStack.popPose();
        super.submit(renderState, poseStack, nodeCollector, cameraRenderState);
    }
}
