package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class NarakaRenderTargets {
    private static final int KAWASE_HEIGHT = 1024;

    public final RenderTarget ryoikiMask;
    public final RenderTarget bloomMask;
    public final RenderTarget longinus;
    public final RenderTarget[] kawase = new RenderTarget[6];

    private static RenderTarget createTextureTarget(int width, int height) {
        RenderTarget renderTarget = new TextureTarget(width, height, true, Minecraft.ON_OSX);
        renderTarget.setClearColor(0, 0, 0, 0);
        renderTarget.setFilterMode(GL11.GL_LINEAR);
        return renderTarget;
    }

    public NarakaRenderTargets(Minecraft minecraft) {
        Window window = minecraft.getWindow();
        int width = window.getWidth();
        int height = window.getHeight();

        ryoikiMask = createTextureTarget(width, height);
        bloomMask = createTextureTarget(width, height);
        longinus = createTextureTarget(width, height);

        float aspect = (float) width / height;
        height = KAWASE_HEIGHT;
        width = (int) (aspect * height);
        int div = 1;
        for (int index = 0; index < kawase.length; index++) {
            RenderTarget target = new TextureTarget(width / div, height / div, false, Minecraft.ON_OSX);
            target.setClearColor(0, 0, 0, 0);
            kawase[index] = target;
            div *= 2;
        }
    }

    public void clear() {
        ryoikiMask.clear(Minecraft.ON_OSX);
        bloomMask.clear(Minecraft.ON_OSX);
        longinus.clear(Minecraft.ON_OSX);

        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    public void resize(int width, int height) {
        ryoikiMask.resize(width, height, Minecraft.ON_OSX);
        bloomMask.resize(width, height, Minecraft.ON_OSX);
        longinus.resize(width, height, Minecraft.ON_OSX);

        float aspect = (float) width / height;
        height = KAWASE_HEIGHT;
        width = (int) (aspect * height);
        for (RenderTarget renderTarget : kawase) {
            renderTarget.resize(width, height, Minecraft.ON_OSX);
            width /= 2;
            height /= 2;
        }
    }

    public void destroyBuffers() {
        ryoikiMask.destroyBuffers();
        bloomMask.destroyBuffers();
        longinus.destroyBuffers();
        for (RenderTarget bloom : kawase)
            bloom.destroyBuffers();
    }
}
