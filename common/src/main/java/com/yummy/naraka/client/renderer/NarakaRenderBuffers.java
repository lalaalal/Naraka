package com.yummy.naraka.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;

public interface NarakaRenderBuffers {
    static NarakaRenderBuffers naraka$get() {
        return (NarakaRenderBuffers) Minecraft.getInstance().renderBuffers();
    }

    MultiBufferSource.BufferSource naraka$getRyoikiMask();

    MultiBufferSource.BufferSource naraka$getBloomMask();
}
