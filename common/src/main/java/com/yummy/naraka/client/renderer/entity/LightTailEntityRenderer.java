package com.yummy.naraka.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.renderer.entity.state.LightTailEntityRenderState;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.world.entity.LightTailEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.stream.Collectors;

public abstract class LightTailEntityRenderer<T extends LightTailEntity, S extends LightTailEntityRenderState> extends EntityRenderer<T, S> {
    protected LightTailEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void extractRenderState(T entity, S renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);
        renderState.tailPositions = entity.getTailPositions(partialTick)
                .stream()
                .map(position -> position.subtract(entity.getPosition(partialTick)))
                .map(Vec3::toVector3f)
                .collect(Collectors.toList());
        renderState.tailPositions.addFirst(new Vector3f());
        renderState.tailColor = entity.getTailColor();
        renderState.tailWidth = 0.15f;

        renderState.tailAlphas.clear();
        for (int index = 0; index < renderState.tailPositions.size(); index++) {
            float delta = index / (float) renderState.tailPositions.size();
            int alpha = calculateAlpha(delta);
            if (delta > 0.4) {
                float nextDelta = (index + entity.getTailUpdateCount()) / (float) renderState.tailPositions.size();
                int nextAlpha = calculateAlpha(nextDelta);
                alpha = Mth.lerpInt(partialTick, alpha, nextAlpha);
            }
            renderState.tailAlphas.add(alpha);
        }
    }

    @Override
    protected AABB getBoundingBoxForCulling(T entity, float partialTicks) {
        AABB boundingBox = super.getBoundingBoxForCulling(entity, partialTicks);
        double maxX = boundingBox.maxX, maxY = boundingBox.maxY, maxZ = boundingBox.maxZ;
        double minX = boundingBox.minX, minY = boundingBox.minY, minZ = boundingBox.minZ;
        for (Vec3 position : entity.getTailPositions(1)) {
            maxX = Math.max(position.x, maxX);
            maxY = Math.max(position.y, maxY);
            maxZ = Math.max(position.z, maxZ);
            minX = Math.min(position.x, minX);
            minY = Math.min(position.y, minY);
            minZ = Math.min(position.z, minZ);
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Override
    public void submit(S entityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        super.submit(entityRenderState, poseStack, submitNodeCollector, cameraRenderState);
        submitTail(entityRenderState, poseStack, submitNodeCollector);
    }

    protected void submitTail(S renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        poseStack.pushPose();
        poseStack.translate(0, 0.25, 0);
        int middle = renderState.tailPositions.size() / 3;
        submitNodeCollector.submitCustomGeometry(poseStack, NarakaRenderTypes.bloomMask(), (pose, vertexConsumer) -> {
            for (int index = 0; index < middle; index++)
                renderTailPart(renderState, index, pose, vertexConsumer);
        });
        submitNodeCollector.submitCustomGeometry(poseStack, NarakaRenderTypes.bloomMask(), (pose, vertexConsumer) -> {
            for (int index = middle; index < renderState.tailPositions.size() - 1; index++)
                renderTailPart(renderState, index, pose, vertexConsumer);
        });

        poseStack.popPose();
    }

    private void renderTailPart(S renderState, int index, PoseStack.Pose pose, VertexConsumer vertexConsumer) {
        float partSize = 1 / (float) renderState.tailPositions.size();

        Vector3f from = renderState.tailPositions.get(index);
        Vector3f to = renderState.tailPositions.get(index + 1);
        float delta = index / (float) renderState.tailPositions.size();
        int alpha = renderState.tailAlphas.get(index);

        renderTailPart(renderState, pose, vertexConsumer, from, to, delta, partSize, ARGB.color(alpha, renderState.tailColor));
    }

    private int calculateAlpha(float delta) {
        int alpha = NarakaRenderUtils.MAX_TAIL_ALPHA;
        if (delta > 0.5)
            alpha = (int) (NarakaRenderUtils.MAX_TAIL_ALPHA * (1 - (delta - 0.5) * 2.0));
        if (delta >= 1)
            return 0;
        return alpha;
    }

    protected void renderTailPart(S renderState, PoseStack.Pose pose, VertexConsumer vertexConsumer, Vector3f from, Vector3f to, float index, float size, int color) {
        NarakaRenderUtils.renderFlatImage(pose, vertexConsumer,
                NarakaRenderUtils.createVertices(from, to, renderState.tailWidth, NarakaRenderUtils::modifyY), index, index, size, size,
                LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color
        );
    }
}
