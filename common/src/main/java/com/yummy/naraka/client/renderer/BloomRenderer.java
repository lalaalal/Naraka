package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.yummy.naraka.client.NarakaRenderPipelines;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderPassLayouts;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

public class BloomRenderer {
    private static final int BLOOM_CONFIG_SIZE = new Std140SizeCalculator()
            .putFloat()
            .get();

    private final NarakaRenderTargets narakaRenderTargets;
    private final GpuBuffer bloomConfig = RenderSystem.getDevice().createBuffer(() -> "BloomConfig UBO", 136, BLOOM_CONFIG_SIZE);
    private boolean currentFrameRendersBloom;

    public BloomRenderer(NarakaRenderTargets narakaRenderTargets) {
        this.narakaRenderTargets = narakaRenderTargets;
    }

    public void updateBloomState(boolean currentFrameRendersBloom) {
        this.currentFrameRendersBloom = currentFrameRendersBloom;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer byteBuffer = Std140Builder.onStack(stack, BLOOM_CONFIG_SIZE)
                    .putFloat(NarakaConfig.CLIENT.bloomMultiplier.getValue())
                    .get();
            RenderSystem.getDevice()
                    .createCommandEncoder()
                    .writeToBuffer(bloomConfig.slice(), byteBuffer);
        }
    }

    public void executeBloomMask(NarakaPreparedFrameExtension narakaPreparedFrameExtension, RenderTarget mainTarget) {
        if (!currentFrameRendersBloom)
            return;

        NarakaRenderUtils.executeNarakaPhase("Bloom Mask", narakaPreparedFrameExtension, mainTarget, narakaRenderTargets.bloomMask, RenderTypeGroup.BLOOM_MASK);

        drawKawase("Bloom Mask", narakaRenderTargets.bloomMask, narakaRenderTargets.kawase[1], NarakaRenderPipelines.KAWASE_DOWN);
        for (int index = 1; index < narakaRenderTargets.kawase.length - 1; index++)
            drawKawase("Kawase Down", narakaRenderTargets.kawase[index], narakaRenderTargets.kawase[index + 1], NarakaRenderPipelines.KAWASE_DOWN);
        for (int index = narakaRenderTargets.kawase.length - 1; index > 0; index--)
            drawKawase("Kawase Up", narakaRenderTargets.kawase[index], narakaRenderTargets.kawase[index - 1], NarakaRenderPipelines.KAWASE_UP);
    }

    private void drawKawase(String name, RenderTarget input, RenderTarget output, RenderPipeline pipeline) {
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(output.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> name, RenderPassLayouts.COLOR_ONLY, output.getColorTextureView(), Optional.of(LevelRenderer.ZERO_CLEAR_COLOR), null, OptionalDouble.empty())
        ) {
            renderPass.setUniform("InSampler", input.getColorTextureView(), sampler);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, renderPass.activeSubpass()));
            renderPass.draw(3, 1, 0, 0);
        }
    }

    public void executeBloomComposite(RenderTarget mainTarget) {
        if (!currentFrameRendersBloom)
            return;

        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(mainTarget.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Bloom Composite", RenderPassLayouts.COLOR_ONLY, mainTarget.getColorTextureView())
        ) {
            renderPass.setUniform("MaskSampler", narakaRenderTargets.bloomMask.getColorTextureView(), sampler);
            renderPass.setUniform("BloomSampler", narakaRenderTargets.kawase[0].getColorTextureView(), sampler);
            renderPass.setUniform("BloomConfig", bloomConfig);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(NarakaRenderPipelines.BLOOM_COMPOSITE, renderPass.activeSubpass()));
            renderPass.draw(3, 1, 0, 0);
        }
    }
}
