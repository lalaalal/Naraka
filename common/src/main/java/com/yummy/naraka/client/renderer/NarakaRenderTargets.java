package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Window;
import com.yummy.naraka.NarakaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.resources.Identifier;

public class NarakaRenderTargets {
    public static final Identifier RYOIKI_MASK = NarakaMod.identifier("ryoiki_mask");
    public static final Identifier BLOOM_MASK = NarakaMod.identifier("bloom_mask");

    public static final OutputTarget LONGINUS_TARGET = new OutputTarget("longinus", () -> RenderTargetsAccess.naraka$get().longinus);
    public static final OutputTarget LONGINUS_CUTOUT_TARGET = new OutputTarget("longinus", () -> RenderTargetsAccess.naraka$get().longinusCutout);
    public static final OutputTarget RYOIKI_MASK_TARGET = new OutputTarget("ryoiki_mask", () -> RenderTargetsAccess.naraka$get().ryoikiMask);
    public static final OutputTarget BLOOM_MASK_TARGET = new OutputTarget("bloom_mask", () -> RenderTargetsAccess.naraka$get().bloomMask);

    public final RenderTarget longinus;
    public final RenderTarget longinusCutout;
    public final RenderTarget ryoikiMask;
    public final RenderTarget bloomMask;
    public final RenderTarget[] kawase = new RenderTarget[6];

    public NarakaRenderTargets(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();

        longinus = new TextureTarget("Longinus", width, height, true);
        longinusCutout = new TextureTarget("Longinus Cutout", width, height, true);
        ryoikiMask = new TextureTarget("Ryoiki Mask", width, height, true);
        bloomMask = new TextureTarget("Bloom Mask", width, height, true);

        int div = 1;
        for (int index = 0; index < kawase.length; index++) {
            RenderTarget target = new TextureTarget("Kawase 1/" + div, width / div, height / div, false);
            kawase[index] = target;
            div *= 2;
        }
    }

    public void resize(int width, int height) {
        longinus.resize(width, height);
        longinusCutout.resize(width, height);
        ryoikiMask.resize(width, height);
        bloomMask.resize(width, height);
        for (RenderTarget bloom : kawase) {
            bloom.resize(width, height);
            width /= 2;
            height /= 2;
        }
    }

    public void destroyBuffers() {
        longinus.destroyBuffers();
        longinusCutout.destroyBuffers();
        ryoikiMask.destroyBuffers();
        bloomMask.destroyBuffers();
        for (RenderTarget bloom : kawase)
            bloom.destroyBuffers();
    }
}
