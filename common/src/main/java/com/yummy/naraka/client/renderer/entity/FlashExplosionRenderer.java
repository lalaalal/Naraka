package com.yummy.naraka.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.renderer.entity.state.FlashExplosionRenderState;
import com.yummy.naraka.world.entity.FlashExplosion;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.ARGB;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;

public class FlashExplosionRenderer extends EntityRenderer<FlashExplosion, FlashExplosionRenderState> {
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
    public FlashExplosionRenderState createRenderState() {
        return new FlashExplosionRenderState();
    }

    @Override
    public void extractRenderState(FlashExplosion entity, FlashExplosionRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.size = entity.getSize(partialTicks);
        state.alpha = entity.getAlpha(partialTicks);
    }

    @Override
    public boolean shouldRender(FlashExplosion entity, Frustum culler, double camX, double camY, double camZ, float partialTicks) {
        return true;
    }

    @Override
    public void submit(FlashExplosionRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        super.submit(state, poseStack, submitNodeCollector, camera);
        poseStack.pushPose();
        poseStack.scale(state.size, state.size, state.size);
        submitNodeCollector.submitCustomGeometry(poseStack, NarakaRenderTypes.bloomMask(), (pose, buffer) -> renderSphere(pose, buffer, ARGB.white(state.alpha)));

        poseStack.popPose();
    }

    private void renderSphere(PoseStack.Pose pose, VertexConsumer vertexConsumer, int color) {
        for (int index : indices) {
            vertexConsumer.addVertex(pose, vertices[index]).setColor(color);
        }
    }
}
