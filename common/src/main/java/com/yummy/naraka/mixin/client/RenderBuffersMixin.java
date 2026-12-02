package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.NarakaRenderPipelines;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import com.yummy.naraka.util.IrisCompat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.rendertype.RenderType;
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
    private final Map<RenderPipeline, MultiBufferSource.BufferSource> naraka$byRenderType = new HashMap<>();

    @Unique
    private MultiBufferSource.BufferSource naraka$register(RenderPipeline pipeline) {
        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
        naraka$byRenderType.put(pipeline, bufferSource);
        return bufferSource;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initializeNarakaBuffers(int maxSectionBuilders, CallbackInfo ci) {
        naraka$register(NarakaRenderPipelines.RYOIKI_MASK);
        naraka$register(NarakaRenderPipelines.BLOOM_MASK);
        naraka$register(NarakaRenderPipelines.LONGINUS);
        naraka$register(NarakaRenderPipelines.LONGINUS_CUTOUT);
    }

    @Override
    public MultiBufferSource.BufferSource naraka$getBufferSource(RenderPipeline renderPipeline) {
        return naraka$byRenderType.get(renderPipeline);
    }

    @Override
    public VertexConsumer naraka$getBuffer(RenderType renderType, VertexConsumer fallback) {
        if (IrisCompat.isRenderingShadowPass())
            return fallback;
        if (naraka$byRenderType.containsKey(renderType.pipeline()))
            return naraka$byRenderType.get(renderType.pipeline())
                    .getBuffer(renderType);
        return fallback;
    }

    @Override
    public void naraka$endAllBatches() {
        for (MultiBufferSource.BufferSource value : naraka$byRenderType.values())
            value.endBatch();
    }
}
