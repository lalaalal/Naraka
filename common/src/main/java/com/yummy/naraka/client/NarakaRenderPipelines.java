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
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

import java.util.Optional;

public final class NarakaRenderPipelines {
    public static final RenderPipeline.Snippet LONGINUS_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withVertexShader(NarakaMod.identifier("core/longinus"))
            .withFragmentShader(NarakaMod.identifier("core/longinus"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withShaderDefine("LONGINUS_LAYERS", 16)
            .buildSnippet();

    public static final RenderPipeline.Snippet KAWASE_SNIPPET = RenderPipeline.builder()
            .withVertexShader("core/screentriangle")
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .buildSnippet();

    public static final RenderPipeline RYOIKI_MASK = RenderPipelineRegistry.register(
            RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/ryoiki_mask"))
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .build(),
            RenderPassLayouts.COLOR_DEPTH
    );

    public static final RenderPipeline CLEAR_HAND_MASK = RenderPipelineRegistry.register(
            RenderPipeline.builder()
                    .withLocation(NarakaMod.identifier("pipeline/clear_hand_mask"))
                    .withVertexShader("core/screentriangle")
                    .withFragmentShader(NarakaMod.identifier("core/clear_hand_mask"))
                    .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
                    .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .build(),
            RenderPassLayouts.COLOR_ONLY
    );

    public static final RenderPipeline LONGINUS_CUTOUT = RenderPipelineRegistry.register(
            RenderPipeline.builder(LONGINUS_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/longinus_cutout"))
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                    .withShaderDefine("CUTOUT")
                    .build(),
            RenderPassLayouts.COLOR_DEPTH
    );

    public static final RenderPipeline LONGINUS = RenderPipelineRegistry.register(
            RenderPipeline.builder(LONGINUS_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/longinus"))
                    .withVertexBinding(0, DefaultVertexFormat.POSITION)
                    .build(),
            RenderPassLayouts.COLOR_DEPTH
    );

    public static final RenderPipeline BLIT_LONGINUS = RenderPipelineRegistry.register(
            RenderPipeline.builder()
                    .withLocation(NarakaMod.identifier("pipeline/blit_longinus"))
                    .withVertexShader("core/screentriangle")
                    .withFragmentShader("core/blit_screen")
                    .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
                    .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                    .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.ENTITY_OUTLINE_BLIT), ColorTargetState.WRITE_COLOR))
                    .build(),
            RenderPassLayouts.COLOR_ONLY
    );

    public static final RenderPipeline KAWASE_DOWN = RenderPipelineRegistry.register(
            RenderPipeline.builder(KAWASE_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/kawase_down"))
                    .withFragmentShader(NarakaMod.identifier("core/kawase_down"))
                    .build(),
            RenderPassLayouts.COLOR_ONLY
    );

    public static final RenderPipeline KAWASE_UP = RenderPipelineRegistry.register(
            RenderPipeline.builder(KAWASE_SNIPPET)
                    .withLocation(NarakaMod.identifier("pipeline/kawase_up"))
                    .withFragmentShader(NarakaMod.identifier("core/kawase_up"))
                    .build(),
            RenderPassLayouts.COLOR_ONLY
    );

    public static final RenderPipeline BLOOM_MASK = RenderPipelineRegistry.register(
            RenderPipeline.builder()
                    .withLocation(NarakaMod.identifier("pipeline/bloom_mask"))
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), ColorTargetState.WRITE_ALL))
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .build(),
            RenderPassLayouts.COLOR_DEPTH
    );

    public static final RenderPipeline BLOOM_COMPOSITE = RenderPipelineRegistry.register(
            RenderPipeline.builder()
                    .withLocation(NarakaMod.identifier("pipeline/bloom_composite"))
                    .withVertexShader("core/screentriangle")
                    .withFragmentShader(NarakaMod.identifier("core/bloom_composite"))
                    .withBindGroupLayout(NarakaBindGroupLayouts.MASK_SAMPLER)
                    .withBindGroupLayout(NarakaBindGroupLayouts.BLOOM_SAMPLER)
                    .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                    .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.ADDITIVE), ColorTargetState.WRITE_ALL))
                    .build(),
            RenderPassLayouts.COLOR_ONLY
    );

    public static void initialize() {

    }
}
