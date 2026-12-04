package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class NarakaRenderTargets {
    public final RenderTarget ryoikiMask;
    public final RenderTarget bloomMask;
    public final RenderTarget[] kawase = new RenderTarget[6];

    public NarakaRenderTargets(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();

        ryoikiMask = new TextureTarget(window.getWidth(), window.getHeight(), true, Minecraft.ON_OSX);
        ryoikiMask.setClearColor(0, 0, 0, 0);

        bloomMask = new TextureTarget(window.getWidth(), window.getHeight(), true, Minecraft.ON_OSX);
        bloomMask.setClearColor(0, 0, 0, 0);
        bloomMask.setFilterMode(GL11.GL_LINEAR);

        int div = 1;
        for (int index = 0; index < kawase.length; index++) {
            RenderTarget target = new TextureTarget(width / div, height / div, false, Minecraft.ON_OSX);
            target.setClearColor(0, 0, 0, 0);
            target.setFilterMode(GL11.GL_LINEAR);
            kawase[index] = target;
            div *= 2;
        }
    }

    public void clear() {
        ryoikiMask.clear(Minecraft.ON_OSX);
        bloomMask.clear(Minecraft.ON_OSX);

        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    public void resize(int width, int height) {
        ryoikiMask.resize(width, height, Minecraft.ON_OSX);
        bloomMask.resize(width, height, Minecraft.ON_OSX);
        bloomMask.setFilterMode(GL11.GL_LINEAR);

        for (RenderTarget bloom : kawase) {
            bloom.resize(width, height, Minecraft.ON_OSX);
            bloom.setFilterMode(GL11.GL_LINEAR);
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
