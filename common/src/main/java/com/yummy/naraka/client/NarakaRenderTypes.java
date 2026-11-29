package com.yummy.naraka.client;

import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

public final class NarakaRenderTypes {
    private static final Function<Identifier, RenderType> LONGINUS_CUTOUT = Util.memoize(texture -> RenderType.create(
            "longinus_cutout",
            RenderSetup.builder(NarakaRenderPipelines.LONGINUS_CUTOUT)
                    .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
                    .withTexture("Sampler1", NarakaTextures.LONGINUS)
                    .withTexture("Sampler2", texture)
                    .createRenderSetup()
    ));

    private static final RenderType LONGINUS = RenderType.create(
            "longinus",
            RenderSetup.builder(NarakaRenderPipelines.LONGINUS)
                    .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
                    .withTexture("Sampler1", NarakaTextures.LONGINUS)
                    .createRenderSetup()
    );

    private static final RenderType RYOIKI_MASK = RenderType.create(
            "ryoiki_mask",
            RenderSetup.builder(NarakaRenderPipelines.RYOIKI_MASK)
                    .createRenderSetup()
    );

    private static final RenderType BLOOM_MASK = RenderType.create(
            "bloom_mask",
            RenderSetup.builder(NarakaRenderPipelines.BLOOM_MASK)
                    .sortOnUpload()
                    .createRenderSetup()
    );

    public static RenderType longinus() {
        return LONGINUS;
    }

    public static RenderType longinusCutout(Identifier texture) {
        return LONGINUS_CUTOUT.apply(texture);
    }

    public static RenderType ryoikiMask() {
        return RYOIKI_MASK;
    }

    public static RenderType bloomMask() {
        return BLOOM_MASK;
    }

    public static RenderType emissive() {
        if (NarakaClientContext.SHADER_ENABLED.getValue())
            return RenderTypes.entityTranslucentEmissive(NarakaTextures.AREA_EFFECT);
        return RenderTypes.lightning();
    }

    public static void initialize() {

    }
}
