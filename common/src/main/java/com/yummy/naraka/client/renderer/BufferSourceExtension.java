package com.yummy.naraka.client.renderer;

import net.minecraft.client.renderer.MultiBufferSource;

public interface BufferSourceExtension {
    void naraka$disableEarlyFlush();

    void naraka$alwaysFixedBufferBuilder();

    MultiBufferSource.BufferSource naraka$self();
}
