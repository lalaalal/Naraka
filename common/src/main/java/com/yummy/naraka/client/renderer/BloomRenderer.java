package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.yummy.naraka.client.NarakaShaders;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.Objects;

public class BloomRenderer {
    private final NarakaRenderTargets narakaRenderTargets;

    public BloomRenderer(NarakaRenderTargets narakaRenderTargets) {
        this.narakaRenderTargets = narakaRenderTargets;
    }

    public void executeBloomMask(RenderTarget mainTarget) {
//        NarakaRenderUtils.copyDepth(mainTarget, narakaRenderTargets.bloomMask);
        narakaRenderTargets.bloomMask.copyDepthFrom(mainTarget);
        NarakaRenderBuffers.naraka$get().naraka$endBatches(RenderTypeGroup.BLOOM_MASK);
        drawKawase(narakaRenderTargets.bloomMask, narakaRenderTargets.kawase[1], NarakaShaders.kawaseDown());
        for (int index = 1; index < narakaRenderTargets.kawase.length - 1; index++)
            drawKawase(narakaRenderTargets.kawase[index], narakaRenderTargets.kawase[index + 1], NarakaShaders.kawaseDown());
        for (int index = narakaRenderTargets.kawase.length - 1; index > 0; index--)
            drawKawase(narakaRenderTargets.kawase[index], narakaRenderTargets.kawase[index - 1], NarakaShaders.kawaseUp());
        mainTarget.bindWrite(true);
    }

    private void drawKawase(RenderTarget input, RenderTarget output, ShaderInstance shaderInstance) {
        output.bindWrite(true);
        input.setFilterMode(GL11.GL_LINEAR);
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.colorMask(true, true, true, true);
        shaderInstance.setSampler("InSampler", input.getColorTextureId());

        Matrix4f matrix4f = (new Matrix4f()).setOrtho(0.0F, output.width, output.height, 0.0F, 1000.0F, 3000.0F);
        RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z);
        if (shaderInstance.MODEL_VIEW_MATRIX != null) {
            shaderInstance.MODEL_VIEW_MATRIX.set((new Matrix4f()).translation(0.0F, 0.0F, -2000.0F));
        }

        if (shaderInstance.PROJECTION_MATRIX != null) {
            shaderInstance.PROJECTION_MATRIX.set(matrix4f);
        }

        shaderInstance.apply();
        NarakaRenderUtils.drawFullScreenBuffer(output);
        shaderInstance.clear();

        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }

    public void executeBloomComposite(RenderTarget mainTarget) {
        mainTarget.bindWrite(true);

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.depthMask(false);
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        ShaderInstance shaderInstance = Objects.requireNonNull(NarakaShaders.bloomComposite());
        shaderInstance.setSampler("MaskSampler", narakaRenderTargets.bloomMask.getColorTextureId());
        shaderInstance.setSampler("BloomSampler", narakaRenderTargets.kawase[0].getColorTextureId());
        shaderInstance.safeGetUniform("intensity").set(NarakaConfig.CLIENT.bloomMultiplier.getValue());

        Matrix4f matrix4f = (new Matrix4f()).setOrtho(0.0F, mainTarget.width, mainTarget.height, 0.0F, 1000.0F, 3000.0F);
        RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z);
        if (shaderInstance.MODEL_VIEW_MATRIX != null) {
            shaderInstance.MODEL_VIEW_MATRIX.set((new Matrix4f()).translation(0.0F, 0.0F, -2000.0F));
        }

        if (shaderInstance.PROJECTION_MATRIX != null) {
            shaderInstance.PROJECTION_MATRIX.set(matrix4f);
        }

        shaderInstance.apply();
        NarakaRenderUtils.drawFullScreenBuffer(mainTarget);
        shaderInstance.clear();

        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
    }
}
