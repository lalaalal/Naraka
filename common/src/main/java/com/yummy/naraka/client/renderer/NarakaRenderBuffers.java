package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.RenderTypeGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

public interface NarakaRenderBuffers {
    static NarakaRenderBuffers naraka$get() {
        return (NarakaRenderBuffers) Minecraft.getInstance().renderBuffers();
    }

    MultiBufferSource.BufferSource naraka$getHandBuffer();

    MultiBufferSource.BufferSource naraka$getBufferSource(RenderTypeGroup group);

    VertexConsumer naraka$getBuffer(RenderType renderType, VertexConsumer fallback);

    void naraka$endBatches(RenderTypeGroup renderTypeGroup);

    void naraka$close();
}
