package com.yummy.naraka.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.util.NarakaUtils;
import com.yummy.naraka.world.entity.ShinyEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class ShinyEffectRenderer extends EntityRenderer<ShinyEffect> {
    public ShinyEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(ShinyEffect livingEntity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(ShinyEffect entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float ageInTicks = entity.tickCount + partialTick;

        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getRotation()));
        VertexConsumer vertexConsumer = bufferSource.getBuffer(NarakaRenderTypes.emissive());
        if (entity.isRyoikiMask()) {
            VertexConsumer ryoikiBuffer = NarakaRenderBuffers.naraka$get()
                    .naraka$getBuffer(NarakaRenderTypes.ryoikiMask(), vertexConsumer);
            renderShiny(ageInTicks, entity.getLifetime(), entity.getScale(), entity.isVertical(), entity.getColor(), poseStack, ryoikiBuffer);
        } else {
            renderShiny(ageInTicks, entity.getLifetime(), entity.getScale(), entity.isVertical(), entity.getColor(), poseStack, vertexConsumer);
        }
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ShinyEffect entity) {
        return NarakaMod.location("empty");
    }


    public static void renderShiny(float tick, int lifetime, float scale, boolean isVertical, int color, PoseStack poseStack, VertexConsumer vertexConsumer) {
        if (tick < 0 || tick > lifetime)
            return;

        Minecraft minecraft = Minecraft.getInstance();
        Entity camera = minecraft.getCameraEntity();
        if (camera != null)
            renderShiny(tick, lifetime, scale, camera.getYRot() + 180, isVertical, color, poseStack, vertexConsumer);
    }

    public static void renderShiny(float tick, int lifetime, float scale, float yRot, boolean isVertical, int color, PoseStack poseStack, VertexConsumer vertexConsumer) {
        if (tick < 0 || tick > lifetime)
            return;

        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);

        poseStack.mulPose(Axis.YN.rotationDegrees(yRot));
        if (isVertical)
            poseStack.mulPose(Axis.ZN.rotationDegrees(90));
        VertexConsumer bloomBuffer = NarakaRenderBuffers.naraka$get()
                .naraka$getBuffer(NarakaRenderTypes.bloomMask(), vertexConsumer);
        renderShiny(poseStack, vertexConsumer, bloomBuffer, tick, lifetime, color);

        poseStack.mulPose(Axis.ZN.rotationDegrees(90));
        poseStack.scale(0.5f, 0.5f, 0.5f);
        renderShiny(poseStack, vertexConsumer, bloomBuffer, tick, lifetime, color);
        poseStack.popPose();
    }

    private static void renderShiny(PoseStack poseStack, VertexConsumer vertexConsumer, VertexConsumer bloomBuffer, float tick, int lifetime, int color) {
        poseStack.pushPose();
        float width = NarakaUtils.interpolate(tick / lifetime, 0, 20, NarakaUtils::fastStepIn);
        float height = NarakaUtils.interpolate(tick / lifetime, 0.1f, 0, NarakaUtils::fastStepOut);

        NarakaRenderUtils.renderRhombus(poseStack.last(), bloomBuffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, width * 0.75f, height * 5f, 0x88, color);
        NarakaRenderUtils.renderRhombus(poseStack.last(), vertexConsumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, width, height, 0xff, 0xffffff);

        poseStack.popPose();
    }
}
