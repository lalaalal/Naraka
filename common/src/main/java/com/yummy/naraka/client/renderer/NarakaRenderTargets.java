package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Window;
import com.mojang.renderpearl.api.GpuFormat;
import com.yummy.naraka.NarakaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class NarakaRenderTargets {
    public static final Identifier RYOIKI_MASK = NarakaMod.identifier("ryoiki_mask");
    public static final Identifier BLOOM_MASK = NarakaMod.identifier("bloom_mask");

    public final RenderTarget ryoikiMask;
    public final RenderTarget bloomMask;
    public final RenderTarget longinus;
    public final RenderTarget[] kawase = new RenderTarget[6];

    private final List<RenderTarget> renderTargets = new ArrayList<>();

    public NarakaRenderTargets(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();

        ryoikiMask = add(new TextureTarget("Ryoiki Mask", width, height, GpuFormat.RGBA8_UNORM, null));
        bloomMask = add(new TextureTarget("Bloom Mask", width, height, GpuFormat.RGBA8_UNORM, null));
        longinus = add(new TextureTarget("Longinus", width, height, GpuFormat.RGBA8_UNORM, null));

        int div = 1;
        for (int index = 0; index < kawase.length; index++) {
            RenderTarget target = add(new TextureTarget("Kawase 1/" + div, width / div, height / div, GpuFormat.RGBA8_UNORM, null));
            kawase[index] = target;
            div *= 2;
        }
    }

    private RenderTarget add(RenderTarget renderTarget) {
        renderTargets.add(renderTarget);
        return renderTarget;
    }

    public void resize(int width, int height) {
        for (RenderTarget renderTarget : renderTargets)
            renderTarget.resize(width, height);
    }

    public void destroyBuffers() {
        for (RenderTarget renderTarget : kawase)
            renderTarget.destroyBuffers();
    }
}
