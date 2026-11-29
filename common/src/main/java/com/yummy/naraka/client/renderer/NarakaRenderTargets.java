package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Window;
import com.mojang.renderpearl.api.GpuFormat;
import com.yummy.naraka.NarakaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class NarakaRenderTargets {
    public static final Identifier RYOIKI_MASK = NarakaMod.identifier("ryoiki_mask");
    public static final Identifier BLOOM_MASK = NarakaMod.identifier("bloom_mask");

    public final RenderTarget ryoikiMask;
    public final RenderTarget bloomMask;
    public final RenderTarget[] kawase = new RenderTarget[6];

    public NarakaRenderTargets(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();

        ryoikiMask = new TextureTarget("Ryoiki Mask", width, height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
        bloomMask = new TextureTarget("Bloom Mask", width, height, GpuFormat.RGBA8_UNORM, null);

        int div = 1;
        for (int index = 0; index < kawase.length; index++) {
            RenderTarget target = new TextureTarget("Kawase 1/" + div, width / div, height / div, GpuFormat.RGBA8_UNORM, null);
            kawase[index] = target;
            div *= 2;
        }
    }

    public void resize(int width, int height) {
        ryoikiMask.resize(width, height);
        bloomMask.resize(width, height);
        for (RenderTarget bloom : kawase) {
            bloom.resize(width, height);
            width /= 2;
            height /= 2;
        }
    }

    public void destroyBuffers() {
        ryoikiMask.destroyBuffers();
        bloomMask.destroyBuffers();
        for (RenderTarget bloom : kawase)
            bloom.destroyBuffers();
    }
}
