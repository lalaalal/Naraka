package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.util.NarakaRenderUtils;

public class LonginusRenderer {
    private final RenderTarget longinusTarget;

    public LonginusRenderer(NarakaRenderTargets narakaRenderTargets) {
        this.longinusTarget = narakaRenderTargets.longinus;
    }

    public void executeLonginus(RenderTarget mainTarget) {
        NarakaRenderUtils.copyDepth(mainTarget, longinusTarget);
        NarakaRenderBuffers.naraka$get()
                .naraka$endBatches(RenderTypeGroup.LONGINUS);
    }
}
