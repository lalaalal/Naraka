package com.yummy.naraka.client;

import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

public final class NarakaRenderTypes {
    private static final Function<Identifier, RenderType> LONGINUS_CUTOUT = RenderTypeGroup.LONGINUS.memoize(texture -> RenderType.create(
            "longinus_cutout",
            RenderSetup.nonOitBuilder(NarakaRenderPipelines.LONGINUS_CUTOUT)
                    .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
                    .withTexture("Sampler1", NarakaTextures.LONGINUS)
                    .withTexture("Sampler2", texture)
                    .createRenderSetup()
    ));

    private static final RenderType LONGINUS = RenderTypeGroup.LONGINUS.register(
            RenderType.create(
                    "longinus",
                    RenderSetup.nonOitBuilder(NarakaRenderPipelines.LONGINUS)
                            .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
                            .withTexture("Sampler1", NarakaTextures.LONGINUS)
                            .createRenderSetup()
            )
    );

    private static final RenderType RYOIKI_MASK = RenderTypeGroup.RYOIKI_MASK.register(
            RenderType.create(
                    "ryoiki_mask",
                    RenderSetup.nonOitBuilder(NarakaRenderPipelines.RYOIKI_MASK)
                            .createRenderSetup()
            )
    );

    private static final RenderType BLOOM_MASK = RenderTypeGroup.BLOOM_MASK.register(
            RenderType.create(
                    "bloom_mask",
                    RenderSetup.nonOitBuilder(NarakaRenderPipelines.BLOOM_MASK)
                            .createRenderSetup()
            )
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
        return RenderTypes.lightning();
    }

    public static void initialize() {

    }
}
