package com.yummy.naraka.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public final class NarakaRenderTypes {
    private static final Function<ResourceLocation, RenderType> LONGINUS_CUTOUT = Util.memoize(
            resourceLocation -> RenderType.create(
                    "longinus_cutout",
                    DefaultVertexFormat.POSITION_TEX,
                    VertexFormat.Mode.QUADS,
                    1536,
                    false,
                    false,
                    RenderType.CompositeState.builder()
                            .setShaderState(new RenderStateShard.ShaderStateShard(NarakaShaders::longinusCutout))
                            .setOutputState(NarakaRenderStateShards.LONGINUS_TARGET)
                            .setTextureState(
                                    RenderStateShard.MultiTextureStateShard.builder()
                                            .add(TheEndPortalRenderer.END_SKY_LOCATION, false, false)
                                            .add(NarakaTextures.LONGINUS, false, false)
                                            .add(resourceLocation, false, false)
                                            .build()
                            )
                            .createCompositeState(false)
            )
    );

    private static final RenderType LONGINUS = RenderType.create(
            "longinus",
            DefaultVertexFormat.POSITION,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(NarakaShaders::longinus))
                    .setOutputState(NarakaRenderStateShards.LONGINUS_TARGET)
                    .setTextureState(
                            RenderStateShard.MultiTextureStateShard.builder()
                                    .add(TheEndPortalRenderer.END_SKY_LOCATION, false, false)
                                    .add(NarakaTextures.LONGINUS, false, false)
                                    .build()
                    )
                    .createCompositeState(false)
    );

    private static final RenderType RYOIKI_MASK = RenderType.create(
            "ryoiki_mask",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(NarakaShaders::ryoikiMask))
                    .setOutputState(NarakaRenderStateShards.RYOIKI_MASK_TARGET)
                    .createCompositeState(false)
    );

    private static final RenderType BLOOM_MASK = RenderType.create(
            "bloom_mask",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setCullState(RenderStateShard.NO_CULL)
                    .setShaderState(new RenderStateShard.ShaderStateShard(NarakaShaders::bloomMask))
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setOutputState(NarakaRenderStateShards.BLOOM_MASK_TARGET)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .createCompositeState(false)
    );

    public static RenderType longinus() {
        return LONGINUS;
    }

    public static RenderType longinusCutout(ResourceLocation texture) {
        RenderType renderType = LONGINUS_CUTOUT.apply(texture);
        RenderTypeGroup.LONGINUS.add(renderType);
        return renderType;
    }

    public static RenderType emissive() {
        return RenderType.lightning();
    }

    public static RenderType ryoikiMask() {
        return RYOIKI_MASK;
    }

    public static RenderType bloomMask() {
        return BLOOM_MASK;
    }

    public static void initialize() {
        RenderTypeGroup.RYOIKI_MASK.add(RYOIKI_MASK);
        RenderTypeGroup.BLOOM_MASK.add(BLOOM_MASK);
        RenderTypeGroup.LONGINUS.add(LONGINUS);
    }
}
