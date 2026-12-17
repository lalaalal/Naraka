package com.yummy.naraka.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.NarakaTextures;
import com.yummy.naraka.util.Color;
import com.yummy.naraka.world.entity.FlashExplosion;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;

public class FlashExplosionRenderer extends EntityRenderer<FlashExplosion> {
    private static final int LONGITUDE_SEGMENTS = 32;
    private static final int LATITUDE_SEGMENTS = 16;

    private final Vector3fc[] vertices = createSphereVertices();
    private final int[] indices = createSphereIndices();

    private static Vector3fc[] createSphereVertices() {
        List<Vector3fc> vertices = new ArrayList<>();
        for (int latitude = 0; latitude <= LATITUDE_SEGMENTS; latitude++) {
            double theta = (latitude * Math.PI) / LATITUDE_SEGMENTS;
            double sinTheta = Math.sin(theta);
            double cosTheta = Math.cos(theta);

            for (int longitude = 0; longitude <= LONGITUDE_SEGMENTS; longitude++) {
                double phi = (longitude * 2 * Math.PI) / LONGITUDE_SEGMENTS;
                double sinPhi = Math.sin(phi);
                double cosPhi = Math.cos(phi);

                double x = sinTheta * cosPhi;
                double y = cosTheta;
                double z = sinTheta * sinPhi;

                vertices.add(new Vector3f((float) x, (float) y, (float) z));
            }
        }

        return vertices.toArray(Vector3fc[]::new);
    }

    private static int[] createSphereIndices() {
        int[] indices = new int[4 * LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS];
        int ringStride = LONGITUDE_SEGMENTS + 1;

        int index = 0;
        for (int latitude = 0; latitude < LATITUDE_SEGMENTS; latitude++) {
            for (int longitude = 0; longitude < LONGITUDE_SEGMENTS; longitude++) {
                int i0 = latitude * ringStride + longitude;
                int i1 = i0 + 1;
                int i2 = (latitude + 1) * ringStride + longitude;
                int i3 = i2 + 1;

                indices[index++] = i0;
                indices[index++] = i1;
                indices[index++] = i3;
                indices[index++] = i2;
            }
        }
        return indices;
    }

    public FlashExplosionRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(FlashExplosion livingEntity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(FlashExplosion entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        float size = entity.getSize(partialTick);
        int alpha = entity.getAlpha(partialTick);

        poseStack.pushPose();
        poseStack.scale(size, size, size);
        VertexConsumer vertexConsumer = bufferSource.getBuffer(NarakaRenderTypes.bloomMask());
        renderSphere(poseStack.last(), vertexConsumer, Color.combine(alpha, 0xffffff));

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(FlashExplosion entity) {
        return NarakaTextures.LONGINUS;
    }

    private void renderSphere(PoseStack.Pose pose, VertexConsumer vertexConsumer, int color) {
        for (int index : indices) {
            Vector3fc vertex = vertices[index];
            vertexConsumer.vertex(pose.pose(), vertex.x(), vertex.y(), vertex.z()).color(color).endVertex();
        }
    }
}
