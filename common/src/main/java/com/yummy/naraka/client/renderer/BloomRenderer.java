package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.yummy.naraka.client.NarakaShaders;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL11;

import java.util.Objects;

public class BloomRenderer {
    private final NarakaRenderTargets narakaRenderTargets;

    public BloomRenderer(NarakaRenderTargets narakaRenderTargets) {
        this.narakaRenderTargets = narakaRenderTargets;
    }

    public void executeBloomMask(RenderTarget mainTarget) {
        NarakaRenderUtils.copyDepth(mainTarget, narakaRenderTargets.bloomMask);
        NarakaRenderBuffers.naraka$get().naraka$endBatches(RenderTypeGroup.BLOOM_MASK);
        drawKawase(narakaRenderTargets.bloomMask, narakaRenderTargets.kawase[1], NarakaShaders.kawaseDown());
        for (int index = 1; index < narakaRenderTargets.kawase.length - 1; index++)
            drawKawase(narakaRenderTargets.kawase[index], narakaRenderTargets.kawase[index + 1], NarakaShaders.kawaseDown());
        for (int index = narakaRenderTargets.kawase.length - 1; index > 0; index--)
            drawKawase(narakaRenderTargets.kawase[index], narakaRenderTargets.kawase[index - 1], NarakaShaders.kawaseUp());
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    private void drawKawase(RenderTarget input, RenderTarget output, ShaderInstance shaderInstance) {
        output.bindWrite(true);
        output.setFilterMode(GL11.GL_LINEAR);
        input.setFilterMode(GL11.GL_LINEAR);

        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        shaderInstance.setSampler("InSampler", input.getColorTextureId());
        shaderInstance.apply();
        BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex(0.0F, 0.0F, 0.0F);
        bufferBuilder.vertex(1.0F, 0.0F, 0.0F);
        bufferBuilder.vertex(1.0F, 1.0F, 0.0F);
        bufferBuilder.vertex(0.0F, 1.0F, 0.0F);
        BufferUploader.draw(bufferBuilder.end());
        shaderInstance.clear();

        RenderSystem.enableDepthTest();
    }

    public void executeBloomComposite(RenderTarget mainTarget) {
        mainTarget.bindWrite(false);

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

        ShaderInstance shaderInstance = Objects.requireNonNull(NarakaShaders.bloomComposite());
        shaderInstance.setSampler("MaskSampler", narakaRenderTargets.bloomMask.getColorTextureId());
        shaderInstance.setSampler("BloomSampler", narakaRenderTargets.kawase[0].getColorTextureId());
        shaderInstance.safeGetUniform("intensity").set(NarakaConfig.CLIENT.bloomMultiplier.getValue());
        shaderInstance.apply();
        NarakaRenderUtils.drawFullScreenBuffer();
        shaderInstance.clear();

        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
    }
}
