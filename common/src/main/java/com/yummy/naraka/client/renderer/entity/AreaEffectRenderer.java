package com.yummy.naraka.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.NarakaTextures;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import com.yummy.naraka.util.Color;
import com.yummy.naraka.util.interpolation.EasingFunction;
import com.yummy.naraka.util.interpolation.Interpolation;
import com.yummy.naraka.world.entity.AreaEffect;
import com.yummy.naraka.world.entity.AreaShape;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

public class AreaEffectRenderer extends EntityRenderer<AreaEffect> {
    public AreaEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(AreaEffect livingEntity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    private RenderType getRenderType(AreaEffect entity) {
        if (entity.getMaxAlpha() == 0xff) {
            if (NarakaClientContext.SHADER_ENABLED.getValue())
                return RenderType.entityTranslucent(NarakaTextures.AREA_EFFECT);
            return RenderType.debugQuads();
        }
        return RenderType.lightning();
    }

    private VertexConsumer getBuffer(MultiBufferSource bufferSource, AreaEffect entity) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(getRenderType(entity));
        if (entity.isRyoikiMask())
            return NarakaRenderBuffers.naraka$get()
                    .naraka$getBuffer(NarakaRenderTypes.ryoikiMask(), vertexConsumer);
        return vertexConsumer;
    }

    @Override
    public void render(AreaEffect entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float ageInTicks = entity.tickCount + partialTick;

        int color = entity.getColor();
        int alpha = (int) Interpolation.interpolate(ageInTicks / entity.getLifetime(), 0, entity.getMaxAlpha(), EasingFunction.ARCH_OUT);
        AreaShape shape = entity.getShape();
        poseStack.pushPose();

        VertexConsumer vertexConsumer = getBuffer(bufferSource, entity);

        PoseStack.Pose pose = poseStack.last();
        if (shape == AreaShape.RECTANGLE)
            renderRectangle(pose, vertexConsumer, entity.getXWidth(), entity.getZWidth(), alpha, color);
        if (shape == AreaShape.CIRCLE)
            renderCircle(pose, vertexConsumer, new Vector3f(0, 0.1f, 0), entity.getXWidth() / 2, alpha, color);

        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    public static void renderRectangle(PoseStack.Pose pose, VertexConsumer vertexConsumer, float xWidth, float zWidth, int alpha, int color) {
        float x = xWidth / 2;
        float z = zWidth / 2;
        color = Color.of(color).withAlpha(alpha).pack();
        vertexConsumer.vertex(pose.pose(), x, 0.1f, z)
                .color(color)
                .uv(0, 1)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
        vertexConsumer.vertex(pose.pose(), x, 0.1f, -z)
                .color(color)
                .uv(0, 0)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
        vertexConsumer.vertex(pose.pose(), -x, 0.1f, -z)
                .color(color)
                .uv(1, 0)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
        vertexConsumer.vertex(pose.pose(), -x, 0.1f, z)
                .color(color)
                .uv(1, 1)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
    }

    public static void renderCircle(PoseStack.Pose pose, VertexConsumer vertexConsumer, Vector3f base, float radius, int alpha, int color) {
        float prevTheta = 0;
        float interval = (0.1f / radius);
        for (float theta = interval; prevTheta < Math.PI * 2; theta += interval) {
            float x1 = Mth.cos(prevTheta) * radius + base.x();
            float z1 = Mth.sin(prevTheta) * radius + base.z();

            float currentTheta = Math.min(theta, Mth.PI * 2);
            float x2 = Mth.cos(currentTheta) * radius + base.x();
            float z2 = Mth.sin(currentTheta) * radius + base.z();

            Vector3f v1 = new Vector3f(x1, base.y(), z1);
            Vector3f v2 = new Vector3f(x2, base.y(), z2);

            addVertex(pose, vertexConsumer, v1, 0, 1, alpha, color);
            addVertex(pose, vertexConsumer, base, 0, 0, alpha, color);
            addVertex(pose, vertexConsumer, v2, 1, 0, alpha, color);
            addVertex(pose, vertexConsumer, v1, 1, 1, alpha, color);

            prevTheta = theta;
        }
    }

    private static void addVertex(PoseStack.Pose pose, VertexConsumer vertexConsumer, Vector3f vector, float u, float v, int alpha, int color) {
        color = Color.of(color).withAlpha(alpha).pack();
        vertexConsumer.vertex(pose.pose(), vector.x, vector.y, vector.z)
                .color(color)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(AreaEffect entity) {
        return NarakaTextures.AREA_EFFECT;
    }
}
