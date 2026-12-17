package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.yummy.naraka.client.RenderTypeGroup;

public class RyoikiMaskRenderer {
    private final RenderTarget ryoikiMaskTarget;

    public RyoikiMaskRenderer(NarakaRenderTargets narakaRenderTargets) {
        this.ryoikiMaskTarget = narakaRenderTargets.ryoikiMask;
    }

    public void executeRyoikiMask(RenderTarget mainTarget) {
//        NarakaRenderUtils.copyDepth(mainTarget, ryoikiMaskTarget);
        ryoikiMaskTarget.copyDepthFrom(mainTarget);
        NarakaRenderBuffers.naraka$get()
                .naraka$endBatches(RenderTypeGroup.RYOIKI_MASK);
    }
}
