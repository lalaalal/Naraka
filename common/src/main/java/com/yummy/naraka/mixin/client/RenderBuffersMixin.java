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
    @SuppressWarnings("NotNullFieldNotInitialized")
    @Unique
    private Map<RenderTypeGroup, MultiBufferSource.BufferSource> naraka$buffers;

    @SuppressWarnings("NotNullFieldNotInitialized")
    @Unique
    private MultiBufferSource.BufferSource naraka$handBuffer;

    @Unique
    private BufferSourceExtension naraka$register(RenderTypeGroup group) {
        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
        BufferSourceExtension extension = (BufferSourceExtension) bufferSource;
        extension.naraka$disableEarlyFlush();
        naraka$buffers.put(group, bufferSource);

        return extension;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initialize(int bufferCount, CallbackInfo ci) {
        naraka$buffers = new HashMap<>();
        naraka$handBuffer = MultiBufferSource.immediate(new ByteBufferBuilder(1536));

        naraka$register(RenderTypeGroup.RYOIKI_MASK);
        naraka$register(RenderTypeGroup.BLOOM_MASK);
        naraka$register(RenderTypeGroup.LONGINUS).naraka$alwaysFixedBufferBuilder();
    }

    @Override
    public MultiBufferSource.BufferSource naraka$getHandBuffer() {
        return naraka$handBuffer;
    }

    @Override
    public MultiBufferSource.BufferSource naraka$getBufferSource(RenderTypeGroup group) {
        return naraka$buffers.get(group);
    }

    @Override
    public VertexConsumer naraka$getBuffer(RenderType renderType, VertexConsumer fallback) {
        if (IrisCompat.isRenderingShadowPass())
            return fallback;
        if (IrisCompat.isRenderingHand())
            return naraka$handBuffer.getBuffer(renderType);
        return RenderTypeGroup.get(renderType)
                .map(naraka$buffers::get)
                .map(bufferSource -> bufferSource.getBuffer(renderType))
                .orElse(fallback);
    }
}
