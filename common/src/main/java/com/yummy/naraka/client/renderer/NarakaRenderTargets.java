package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public record NarakaRenderTargets(RenderTarget ryoikiMask) {
    public NarakaRenderTargets(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        this(new TextureTarget(window.getWidth(), window.getHeight(), true, Minecraft.ON_OSX));
        ryoikiMask.setClearColor(0, 0, 0, 0);
    }

    public void resize(int width, int height) {
        ryoikiMask.resize(width, height, Minecraft.ON_OSX);
    }

    public void destroyBuffers() {
        ryoikiMask.destroyBuffers();
    }
}
