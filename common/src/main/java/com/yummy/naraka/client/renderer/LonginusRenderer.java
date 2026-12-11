package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.yummy.naraka.client.NarakaRenderPipelines;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import net.minecraft.client.renderer.RenderPassLayouts;

import java.util.Objects;
import java.util.Optional;

public class LonginusRenderer {
    private final RenderTarget longinusTarget;

    public LonginusRenderer(NarakaRenderTargets narakaRenderTargets) {
        this.longinusTarget = narakaRenderTargets.longinus;
    }

    public void executeLonginus(NarakaPreparedFrameExtension narakaPreparedFrameExtension, RenderTarget mainTarget) {
        NarakaRenderUtils.executeNarakaPhase("Longinus", narakaPreparedFrameExtension, mainTarget, longinusTarget, RenderTypeGroup.LONGINUS, Optional.empty());
    }

    public void executeBlitLonginus(RenderTarget mainTarget) {
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(mainTarget.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Longinus", RenderPassLayouts.COLOR_ONLY, mainTarget.getColorTextureView())
        ) {
            renderPass.setUniform("InSampler", longinusTarget.getColorTextureView(), sampler);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(NarakaRenderPipelines.BLIT_LONGINUS, renderPass.activeSubpass()));
            renderPass.draw(3, 1, 0, 0);
        }
    }
}
