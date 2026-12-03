package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(RenderBuffers.class)
public abstract class RenderBuffersMixin implements NarakaRenderBuffers {
    @Unique
    private final Map<ResourceLocation, MultiBufferSource.BufferSource> naraka$buffers = new HashMap<>();

    @Unique
    private void naraka$register(ResourceLocation id) {
        naraka$buffers.put(id, MultiBufferSource.immediate(new ByteBufferBuilder(1536)));
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initialize(int bufferCount, CallbackInfo ci) {
        naraka$register(NarakaRenderBuffers.RYOIKI_MASK);
    }

    @Override
    public MultiBufferSource.BufferSource naraka$getBufferSource(ResourceLocation id) {
        return naraka$buffers.get(id);
    }

    @Override
    public VertexConsumer naraka$getBuffer(ResourceLocation id, RenderType renderType) {
        return naraka$buffers.get(id).getBuffer(renderType);
    }
}
