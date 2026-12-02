package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;

public interface NarakaRenderBuffers {
    static NarakaRenderBuffers naraka$get() {
        return (NarakaRenderBuffers) Minecraft.getInstance().renderBuffers();
    }

    MultiBufferSource.BufferSource naraka$getBufferSource(RenderPipeline renderPipeline);

    VertexConsumer naraka$getBuffer(RenderType renderType, VertexConsumer fallback);

    void naraka$endAllBatches();
}
