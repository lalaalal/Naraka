package com.yummy.naraka.client.renderer;

import net.minecraft.client.Minecraft;

public interface NarakaRenderComponentAccess {
    static NarakaRenderComponentAccess naraka$get() {
        return ((NarakaRenderComponentAccess) Minecraft.getInstance().levelRenderer);
    }

    static NarakaRenderTargets naraka$renderTargets() {
        return naraka$get().naraka$getRenderTargets();
    }

    NarakaRenderTargets naraka$getRenderTargets();

    BloomRenderer naraka$getBloomRenderer();

    LonginusRenderer naraka$getLonginusRenderer();

    RyoikiMaskRenderer naraka$getRyoikiMaskRenderer();
}
