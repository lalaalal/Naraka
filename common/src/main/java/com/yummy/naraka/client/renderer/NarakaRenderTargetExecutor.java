package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.LevelRenderer;

public interface NarakaRenderTargetExecutor {
    static NarakaRenderTargetExecutor naraka$cast(LevelRenderer levelRenderer) {
        return (NarakaRenderTargetExecutor) levelRenderer;
    }

    void naraka$tryExecuteBloomComposite(RenderTarget mainTarget);

    void naraka$tryExecuteLonginus(RenderTarget mainTarget);
}
