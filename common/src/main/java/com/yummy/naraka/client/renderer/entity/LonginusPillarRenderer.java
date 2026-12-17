package com.yummy.naraka.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.NarakaTextures;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.world.entity.LonginusPillar;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class LonginusPillarRenderer extends EntityRenderer<LonginusPillar> {
    public LonginusPillarRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(LonginusPillar livingEntity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(LonginusPillar entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        float ageInTicks = entity.tickCount + partialTick;
        float size = entity.getSize(partialTick);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotation(ageInTicks * 0.05f));
        VertexConsumer bloomBuffer = bufferSource.getBuffer(NarakaRenderTypes.bloomMask());
        NarakaRenderUtils.pillar(bloomBuffer, poseStack.last(), size, size, -10, 256, 0x88ffffff);

        VertexConsumer longinusBuffer = bufferSource.getBuffer(NarakaRenderTypes.longinus());
        NarakaRenderUtils.pillar(longinusBuffer, poseStack.last(), size, size, -10, 256, -1);

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(LonginusPillar entity) {
        return NarakaTextures.LONGINUS;
    }
}
