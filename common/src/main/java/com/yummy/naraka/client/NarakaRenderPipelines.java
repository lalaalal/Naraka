package com.yummy.naraka.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.client.init.RenderPipelineRegistry;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

import java.util.Optional;

public final class NarakaRenderPipelines {
    public static final RenderPipeline.Snippet LONGINUS_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withVertexShader(NarakaMod.identifier("core/longinus"))
            .withFragmentShader(NarakaMod.identifier("core/longinus"))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withShaderDefine("LONGINUS_LAYERS", 16)
            .buildSnippet();

    public static final RenderPipeline.Snippet KAWASE_SNIPPET = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            .withVertexShader("core/screentriangle")
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .buildSnippet();

    public static final RenderPipeline RYOIKI_MASK = RenderPipelineRegistry.register(
            RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withLocation(NarakaMod.identifier("pipeline/ryoiki_mask"))
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .build()
    );

    public static final RenderPipeline CLEAR_HAND_MASK = RenderPipelineRegistry.register(
            RenderPipeline.builder()
                    .withVertexShader("core/screentriangle")
                    .withFragmentShader(NarakaMod.identifier("core/clear_hand_mask"))
                    .withLocation(NarakaMod.identifier("pipeline/clear_hand_mask"))
                    .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                    .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .build()
    );

    public static final RenderPipeline LONGINUS_CUTOUT = RenderPipelineRegistry.register(
            RenderPipeline.builder(LONGINUS_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/longinus_cutout"))
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                    .withShaderDefine("CUTOUT")
                    .build()
    );

    public static final RenderPipeline LONGINUS = RenderPipelineRegistry.register(
            RenderPipeline.builder(LONGINUS_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/longinus"))
                    .withVertexBinding(0, DefaultVertexFormat.POSITION)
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
            RenderPipeline.builder()
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withLocation(NarakaMod.identifier("pipeline/bloom_mask"))
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), ColorTargetState.WRITE_ALL))
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .build()
    );

    public static final RenderPipeline BLOOM_COMPOSITE = RenderPipelineRegistry.register(
            RenderPipeline.builder()
                    .withBindGroupLayout(NarakaBindGroupLayouts.MASK_SAMPLER)
                    .withBindGroupLayout(NarakaBindGroupLayouts.BLOOM_SAMPLER)
                    .withVertexShader("core/screentriangle")
                    .withFragmentShader(NarakaMod.identifier("core/bloom_composite"))
                    .withLocation(NarakaMod.identifier("pipeline/bloom_composite"))
                    .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                    .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.ADDITIVE), ColorTargetState.WRITE_ALL))
                    .build()
    );

    public static void initialize() {

    }
}
