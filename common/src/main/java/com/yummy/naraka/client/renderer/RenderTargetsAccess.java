package com.yummy.naraka.client.renderer;

import net.minecraft.client.Minecraft;

public interface RenderTargetsAccess {
    static NarakaRenderTargets naraka$get() {
        return ((RenderTargetsAccess) Minecraft.getInstance().levelRenderer).naraka$getRenderTargets();
    }

    NarakaRenderTargets naraka$getRenderTargets();
}
