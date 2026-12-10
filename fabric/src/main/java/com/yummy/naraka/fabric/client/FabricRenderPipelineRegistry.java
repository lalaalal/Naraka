package com.yummy.naraka.fabric.client;

import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.yummy.naraka.client.init.RenderPipelineRegistry;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

public final class FabricRenderPipelineRegistry implements RenderPipelineRegistry.Registrar {
    private static final Set<PipelineCache.Key> NARAKA_RENDER_PIPELINES_TO_PRECOMPILE = new HashSet<>();

    public static Stream<PipelineCache.Key> narakaRenderPipelinesToPrecompile() {
        return NARAKA_RENDER_PIPELINES_TO_PRECOMPILE.stream();
    }

    @Override
    public RenderPipeline register(RenderPipeline renderPipeline, RenderPassLayout firstLayout, RenderPassLayout... renderPassLayouts) {
        NARAKA_RENDER_PIPELINES_TO_PRECOMPILE.add(new PipelineCache.Key(renderPipeline, firstLayout.subpass(0)));

        for (RenderPassLayout renderPassLayout : renderPassLayouts) {
            NARAKA_RENDER_PIPELINES_TO_PRECOMPILE.add(new PipelineCache.Key(renderPipeline, renderPassLayout.subpass(0)));
        }

        return renderPipeline;
    }
}
