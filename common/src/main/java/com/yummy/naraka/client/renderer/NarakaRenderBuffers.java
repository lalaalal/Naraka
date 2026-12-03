package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.NarakaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public interface NarakaRenderBuffers {
    ResourceLocation RYOIKI_MASK = NarakaMod.location("ryoiki_mask");

    static NarakaRenderBuffers naraka$get() {
        return (NarakaRenderBuffers) Minecraft.getInstance().renderBuffers();
    }

    MultiBufferSource.BufferSource naraka$getBufferSource(ResourceLocation id);

    VertexConsumer naraka$getBuffer(ResourceLocation id, RenderType renderType);

    default void naraka$endBatch(ResourceLocation id) {
        naraka$getBufferSource(id)
                .endBatch();
    }
}
