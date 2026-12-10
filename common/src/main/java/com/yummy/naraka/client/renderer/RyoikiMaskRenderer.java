package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.yummy.naraka.client.NarakaRenderPipelines;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import net.minecraft.client.renderer.RenderPassLayouts;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class RyoikiMaskRenderer {
    private final RenderTarget ryoikiMaskTarget;

    public RyoikiMaskRenderer(NarakaRenderTargets narakaRenderTargets) {
        this.ryoikiMaskTarget = narakaRenderTargets.ryoikiMask;
    }

    public void executeRyoikiMask(NarakaPreparedFrameExtension narakaPreparedFrameExtension, RenderTarget mainTarget) {
        NarakaRenderUtils.executeNarakaPhase("Ryoiki Mask", narakaPreparedFrameExtension, mainTarget, ryoikiMaskTarget, RenderTypeGroup.RYOIKI_MASK);
    }

    public void clearHandMask(String name, @Nullable GpuTextureView depthTextureView) {
        Objects.requireNonNull(ryoikiMaskTarget.getColorTextureView());
        GpuSampler nearestSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Clear hand from " + name, RenderPassLayouts.COLOR_ONLY, ryoikiMaskTarget.getColorTextureView())) {
            renderPass.setUniform("InSampler", depthTextureView, nearestSampler);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(NarakaRenderPipelines.CLEAR_HAND_MASK, renderPass.activeSubpass()));
            renderPass.draw(3, 1, 0, 0);
        }
    }
}
