package com.yummy.naraka.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yummy.naraka.client.NarakaModelLayers;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.model.AbstractHerobrineModel;
import com.yummy.naraka.client.model.HerobrineScarfModel;
import com.yummy.naraka.client.renderer.entity.ShadowHerobrineRenderer;
import com.yummy.naraka.client.renderer.entity.state.AbstractHerobrineRenderState;
import com.yummy.naraka.client.renderer.entity.state.ScarfMesh;
import com.yummy.naraka.client.renderer.entity.state.WavingScarfRenderState;
import com.yummy.naraka.client.renderer.entity.state.WavingScarfTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class HerobrineScarfLayer<S extends AbstractHerobrineRenderState, M extends AbstractHerobrineModel<S>> extends RenderLayer<S, M> {
    private final HerobrineScarfModel scarfModel;

    public HerobrineScarfLayer(RenderLayerParent<S, M> renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.scarfModel = new HerobrineScarfModel(context.bakeLayer(NarakaModelLayers.HEROBRINE_SCARF));
    }

    private static <S extends AbstractHerobrineRenderState, M extends AbstractHerobrineModel<S>> void applyTranslateAndRotate(PoseStack poseStack, M herobrineModel) {
        herobrineModel.root().translateAndRotate(poseStack);
        herobrineModel.main().translateAndRotate(poseStack);
        herobrineModel.upperBody().translateAndRotate(poseStack);
    }

    private RenderType getOutsideRenderType(S renderState, WavingScarfTexture textureInfo) {
        if (renderState.isShadow)
            return RenderTypes.entityTranslucent(textureInfo.texture(true));
        return RenderTypes.entityCutoutCull(textureInfo.texture(false));
    }

    private RenderType getInsideRenderType(S renderState, WavingScarfTexture textureInfo) {
        if (!renderState.finalModel)
            return getOutsideRenderType(renderState, textureInfo);
        if (renderState.isShadow)
            return RenderTypes.entityTranslucent(textureInfo.texture(true));
        return NarakaRenderTypes.longinusCutout(textureInfo.texture(false));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, S renderState, float yRot, float xRot) {
        if (!renderState.renderScarf)
            return;
        poseStack.pushPose();
        applyTranslateAndRotate(poseStack, getParentModel());
        int color = selectColor(renderState);
        if (renderState.getModelType() != WavingScarfRenderState.ModelType.BIG) {
            RenderType renderType = RenderTypes.entityCutoutCull(renderState.getFixedModelTexture());
            submitNodeCollector.submitModel(scarfModel, renderState, poseStack, renderType, packedLight, OverlayTexture.NO_OVERLAY, color, null, renderState.outlineColor);
        }

        for (ScarfMesh scarfMesh : renderState.scarfRenderState.scarfMeshList) {
            scarfMesh.submit(
                    poseStack, submitNodeCollector,
                    texture -> getOutsideRenderType(renderState, texture),
                    texture -> getInsideRenderType(renderState, texture),
                    packedLight, color
            );
        }

        poseStack.popPose();
    }

    private int selectColor(S renderState) {
        return ShadowHerobrineRenderer.SHADOW_COLOR.withAlpha(renderState.scarfAlpha).pack();
    }
}
