package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.util.NarakaRenderUtils;

public class RyoikiMaskRenderer {
    private final RenderTarget ryoikiMaskTarget;

    public RyoikiMaskRenderer(NarakaRenderTargets narakaRenderTargets) {
        this.ryoikiMaskTarget = narakaRenderTargets.ryoikiMask;
    }

    public void executeRyoikiMask(RenderTarget mainTarget) {
        NarakaRenderUtils.copyDepth(mainTarget, ryoikiMaskTarget);
        NarakaRenderBuffers.naraka$get()
                .naraka$endBatches(RenderTypeGroup.RYOIKI_MASK);
    }
}
