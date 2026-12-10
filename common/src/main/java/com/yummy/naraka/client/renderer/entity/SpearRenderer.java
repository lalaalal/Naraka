package com.yummy.naraka.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yummy.naraka.client.NarakaModelLayers;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.NarakaTextures;
import com.yummy.naraka.client.model.SpearModel;
import com.yummy.naraka.client.model.SpearOfLonginusModel;
import com.yummy.naraka.client.renderer.entity.state.SpearRenderState;
import com.yummy.naraka.world.entity.NarakaEntityTypes;
import com.yummy.naraka.world.entity.Spear;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.EntityType;

import java.util.Map;

public class SpearRenderer extends EntityRenderer<Spear, SpearRenderState> {
    private static final Map<EntityType<? extends Spear>, Identifier> TEXTURE_MAP = Map.of(
            NarakaEntityTypes.THROWN_SPEAR.get(), NarakaTextures.SPEAR,
            NarakaEntityTypes.THROWN_MIGHTY_HOLY_SPEAR.get(), NarakaTextures.MIGHTY_HOLY_SPEAR,
            NarakaEntityTypes.THROWN_SPEAR_OF_LONGINUS.get(), NarakaTextures.LONGINUS
    );

    protected final EntityModel<SpearRenderState> model;
    private final int yOffset;

    public static SpearRenderer longinus(EntityRendererProvider.Context context) {
        SpearOfLonginusModel model = new SpearOfLonginusModel(context.bakeLayer(NarakaModelLayers.SPEAR_OF_LONGINUS));
        return new SpearRenderer(context, model, 3);
    }

    public SpearRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SpearModel(context.bakeLayer(NarakaModelLayers.SPEAR));
        this.yOffset = 0;
    }

    public SpearRenderer(EntityRendererProvider.Context context, EntityModel<SpearRenderState> model, int yOffset) {
        super(context);
        this.model = model;
        this.yOffset = yOffset;
    }

    @Override
    public SpearRenderState createRenderState() {
        return new SpearRenderState();
    }

    @Override
    public void extractRenderState(Spear spear, SpearRenderState renderState, float partialTick) {
        super.extractRenderState(spear, renderState, partialTick);
        renderState.setRotation(spear, partialTick);
        renderState.setType(spear);
        renderState.hasFoil = spear.hasFoil();
    }

    @Override
    public boolean shouldRender(Spear spear, Frustum camera, double camX, double camY, double camZ, float partialTicks) {
        return true;
    }

    public Identifier getTextureLocation(SpearRenderState renderState) {
        return TEXTURE_MAP.getOrDefault(renderState.type, NarakaTextures.SPEAR);
    }

    @Override
    public void submit(SpearRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        poseStack.rotate(renderState.yRotation);
        poseStack.rotate(renderState.xRotation);
        poseStack.translate(0, yOffset, 0);

        if (renderState.isLonginus)
            renderState.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        RenderType renderType = model.renderType(getTextureLocation(renderState));
        submitNodeCollector.order(0).submitModel(model, renderState, poseStack, renderType, renderState.lightCoords, OverlayTexture.NO_OVERLAY, renderState.outlineColor);
        if (renderState.hasFoil)
            submitNodeCollector.order(1).submitModel(model, renderState, poseStack, RenderTypes.patternedShieldGlint(), renderState.lightCoords, OverlayTexture.NO_OVERLAY, renderState.outlineColor);

        poseStack.popPose();
    }

    public static void renderShaderLonginus(EntityModel<SpearRenderState> model, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        submitNodeCollector.submitModelPart(model.root(), poseStack, NarakaRenderTypes.longinus(), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null, -1, 0);
    }
}
