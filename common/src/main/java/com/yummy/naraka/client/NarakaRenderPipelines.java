package com.yummy.naraka.client;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.client.init.RenderPipelineRegistry;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.Optional;

public final class NarakaRenderPipelines {
    public static final RenderPipeline.Snippet LONGINUS_SNIPPET = RenderPipeline.builder(
                    RenderPipelines.MATRICES_PROJECTION_SNIPPET,
                    RenderPipelines.FOG_SNIPPET,
                    RenderPipelines.GLOBALS_SNIPPET
            )
            .withVertexShader(NarakaMod.identifier("core/longinus"))
            .withFragmentShader(NarakaMod.identifier("core/longinus"))
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.ADDITIVE), ColorTargetState.WRITE_ALL))
            .withShaderDefine("LONGINUS_LAYERS", 16)
            .buildSnippet();

    public static final RenderPipeline.Snippet KAWASE_SNIPPET = RenderPipeline.builder()
            .withSampler("InSampler")
            .withVertexShader("core/screenquad")
            .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .buildSnippet();

    public static final RenderPipeline RYOIKI_MASK = RenderPipelineRegistry.register(
            RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
                    .withLocation(NarakaMod.identifier("pipeline/ryoiki_mask"))
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .build()
    );

    public static final RenderPipeline CLEAR_HAND_MASK = RenderPipelineRegistry.register(
            RenderPipeline.builder()
                    .withVertexShader("core/screenquad")
                    .withFragmentShader(NarakaMod.identifier("core/clear_hand_mask"))
                    .withLocation(NarakaMod.identifier("pipeline/clear_hand_mask"))
                    .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                    .withSampler("InSampler")
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .build()
    );

    public static final RenderPipeline LONGINUS_CUTOUT = RenderPipelineRegistry.register(
            RenderPipeline.builder(LONGINUS_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/longinus_cutout"))
                    .withVertexFormat(DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS)
                    .withSampler("Sampler2")
                    .withShaderDefine("CUTOUT")
                    .build()
    );

    public static final RenderPipeline LONGINUS = RenderPipelineRegistry.register(
            RenderPipeline.builder(LONGINUS_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/longinus"))
                    .withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS)
                    .build()
    );

    public static final RenderPipeline KAWASE_DOWN = RenderPipelineRegistry.register(
            RenderPipeline.builder(KAWASE_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/kawase_down"))
                    .withFragmentShader(NarakaMod.identifier("core/kawase_down"))
                    .build()
    );

    public static final RenderPipeline KAWASE_UP = RenderPipelineRegistry.register(
            RenderPipeline.builder(KAWASE_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/kawase_up"))
                    .withFragmentShader(NarakaMod.identifier("core/kawase_up"))
                    .build()
    );

    public static final RenderPipeline BLOOM_MASK = RenderPipelineRegistry.register(
            RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withLocation(NarakaMod.identifier("pipeline/bloom_mask"))
                    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
                    .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), ColorTargetState.WRITE_ALL))
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .build()
    );

    public static final RenderPipeline BLOOM_COMPOSITE = RenderPipelineRegistry.register(
            RenderPipeline.builder()
                    .withVertexShader("core/screenquad")
                    .withSampler("MaskSampler")
                    .withSampler("BloomSampler")
                    .withFragmentShader(NarakaMod.identifier("core/bloom_composite"))
                    .withLocation(NarakaMod.identifier("pipeline/bloom_composite"))
                    .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                    .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.ADDITIVE), ColorTargetState.WRITE_ALL))
                    .build()
    );

    public static void initialize() {

    }
}
