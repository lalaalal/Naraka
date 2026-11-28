package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Window;
import com.mojang.renderpearl.api.GpuFormat;
import net.minecraft.client.Minecraft;

public class NarakaRenderTargets {
    public final RenderTarget ryoikiMask;
    public final RenderTarget[] blooms = new RenderTarget[4];

    public NarakaRenderTargets(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();
        ryoikiMask = new TextureTarget("Ryoiki Mask", width, height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
        int div = 1;
        for (int index = 0; index < 4; index++) {
            RenderTarget target = new TextureTarget("Bloom 1/" + div, width / div, height / div, GpuFormat.RGBA8_UNORM, null);
            blooms[index] = target;
            div *= 2;
        }
    }

    public void resize(int width, int height) {
        ryoikiMask.resize(width, height);
        for (RenderTarget bloom : blooms) {
            bloom.resize(width, height);
            width /= 2;
            height /= 2;
        }
    }

    public void destroyBuffers() {
        ryoikiMask.destroyBuffers();
        for (RenderTarget bloom : blooms)
            bloom.destroyBuffers();
    }
}
