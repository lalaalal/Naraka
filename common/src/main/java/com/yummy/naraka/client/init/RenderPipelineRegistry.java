package com.yummy.naraka.client.init;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.yummy.naraka.client.NarakaClientServices;

public abstract class RenderPipelineRegistry {
    public static RenderPipeline register(RenderPipeline renderPipeline, RenderPassLayout firstLayout, RenderPassLayout... renderPassLayouts) {
        return NarakaClientServices.RENDER_PIPELINE_REGISTRY.register(renderPipeline, firstLayout, renderPassLayouts);
    }

    public interface Registrar {
        RenderPipeline register(RenderPipeline renderPipeline, RenderPassLayout firstLayout, RenderPassLayout... renderPassLayouts);
    }
}
