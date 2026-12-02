package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.LevelRenderer;

public interface KawaseBloomExecutor {
    static KawaseBloomExecutor naraka$cast(LevelRenderer levelRenderer) {
        return (KawaseBloomExecutor) levelRenderer;
    }

    void naraka$tryExecuteBloomComposite(RenderTarget mainTarget);
}
