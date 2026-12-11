package com.yummy.naraka.client.renderer;

import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;

public interface DimensionSkyRenderer extends AutoCloseable {
    DimensionSkyRenderer EMPTY = new DimensionSkyRenderer() {
        @Override
        public void renderSky(SkyRenderer skyRenderer, SkyRenderState state, RenderPass renderPass, Vector4f fogColor) {
        }

        @Override
        public void close() {
        }
    };

    static TextureHandle getTexture(Identifier location) {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        return textureManager.getTexture(location);
    }

    void renderSky(SkyRenderer skyRenderer, SkyRenderState state, RenderPass renderPass, Vector4f fogColor);

    @Override
    void close();
}
