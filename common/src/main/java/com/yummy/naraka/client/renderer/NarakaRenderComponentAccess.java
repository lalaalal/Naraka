package com.yummy.naraka.client.renderer;

import net.minecraft.client.Minecraft;

public interface NarakaRenderComponentAccess {
    static NarakaRenderComponentAccess naraka$get() {
        return ((NarakaRenderComponentAccess) Minecraft.getInstance().levelRenderer);
    }

    NarakaRenderTargets naraka$getRenderTargets();

    BloomRenderer naraka$getBloomRenderer();

    LonginusRenderer naraka$getLonginusRenderer();

    RyoikiMaskRenderer naraka$getRyoikiMaskRenderer();
}
