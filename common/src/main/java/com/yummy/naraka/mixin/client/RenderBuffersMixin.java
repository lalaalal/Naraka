package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.BufferSourceExtension;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import com.yummy.naraka.util.IrisCompat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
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
    private final Map<RenderTypeGroup, MultiBufferSource.BufferSource> naraka$buffers = new HashMap<>();

    @Unique
    private void naraka$register(RenderTypeGroup group) {
        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
        ((BufferSourceExtension) bufferSource).naraka$disableEarlyFlush();
        naraka$buffers.put(group, bufferSource);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initialize(int bufferCount, CallbackInfo ci) {
        naraka$register(RenderTypeGroup.RYOIKI_MASK);
        naraka$register(RenderTypeGroup.BLOOM_MASK);
    }

    @Override
    public MultiBufferSource.BufferSource naraka$getBufferSource(RenderTypeGroup group) {
        return naraka$buffers.get(group);
    }

    @Override
    public VertexConsumer naraka$getBuffer(RenderType renderType, VertexConsumer fallback) {
        if (IrisCompat.isRenderingShadowPass())
            return fallback;
        return RenderTypeGroup.get(renderType)
                .map(naraka$buffers::get)
                .map(bufferSource -> bufferSource.getBuffer(renderType))
                .orElse(fallback);
    }
}
