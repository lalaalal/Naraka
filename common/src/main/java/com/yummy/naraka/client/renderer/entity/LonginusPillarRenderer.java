package com.yummy.naraka.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.renderer.entity.state.LonginusPillarRenderState;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.world.entity.LonginusPillar;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;

public class LonginusPillarRenderer extends EntityRenderer<LonginusPillar, LonginusPillarRenderState> {
    public LonginusPillarRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(LonginusPillar entity, Frustum culler, double camX, double camY, double camZ, float partialTicks) {
        return true;
    }

    @Override
    public LonginusPillarRenderState createRenderState() {
        return new LonginusPillarRenderState();
    }

    @Override
    public void extractRenderState(LonginusPillar entity, LonginusPillarRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.size = entity.getSize(partialTicks);
    }

    @Override
    public void submit(LonginusPillarRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        super.submit(state, poseStack, submitNodeCollector, camera);
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotation(state.ageInTicks * 0.05f));
        submitNodeCollector.order(0).submitCustomGeometry(poseStack, NarakaRenderTypes.bloomMask(), renderLonginusPillar(state.size, 0x88ffffff));
        submitNodeCollector.order(1).submitCustomGeometry(poseStack, NarakaRenderTypes.longinus(), renderLonginusPillar(state.size, -1));

        poseStack.popPose();
    }

    private SubmitNodeCollector.CustomGeometryRenderer renderLonginusPillar(float size, int color) {
        return (pose, buffer) -> NarakaRenderUtils.pillar(buffer, pose, size, size, -10, 256, color);
    }
}
