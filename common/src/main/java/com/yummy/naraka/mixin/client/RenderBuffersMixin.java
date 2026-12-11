package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.BufferSourceExtension;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import com.yummy.naraka.client.util.IrisCompat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;

@SuppressWarnings("NotNullFieldNotInitialized")
@Mixin(RenderBuffers.class)
public abstract class RenderBuffersMixin implements NarakaRenderBuffers {
    @Unique
    private List<ByteBufferBuilder> naraka$byteBufferBuilders;

    @Unique
    private Map<RenderTypeGroup, MultiBufferSource.BufferSource> naraka$buffers;

    /**
     * Naraka dedicated hand BufferSource for render type {@link NarakaRenderTypes#longinus()}
     */
    @Unique
    private MultiBufferSource.BufferSource naraka$handBuffer;

    @Unique
    private BufferSourceExtension naraka$register(RenderTypeGroup group) {
        ByteBufferBuilder bufferBuilder = new ByteBufferBuilder(1536);
        naraka$byteBufferBuilders.add(bufferBuilder);
        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(bufferBuilder);
        BufferSourceExtension extension = (BufferSourceExtension) bufferSource;
        extension.naraka$disableEarlyFlush();
        naraka$buffers.put(group, bufferSource);

        return extension;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initialize(int bufferCount, CallbackInfo ci) {
        naraka$byteBufferBuilders = new ArrayList<>();
        naraka$buffers = new HashMap<>();

        ByteBufferBuilder handBufferBuilder = new ByteBufferBuilder(1536);
        naraka$byteBufferBuilders.add(handBufferBuilder);
        naraka$handBuffer = MultiBufferSource.immediate(handBufferBuilder);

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
        Optional<RenderTypeGroup> renderTypeGroup = RenderTypeGroup.get(renderType);
        if (IrisCompat.isRenderingHand() && renderTypeGroup.isPresent())
            return naraka$handBuffer.getBuffer(renderType);
        return renderTypeGroup.map(naraka$buffers::get)
                .map(bufferSource -> bufferSource.getBuffer(renderType))
                .orElse(fallback);
    }

    @Override
    public void naraka$endBatches(RenderTypeGroup renderTypeGroup) {
        MultiBufferSource.BufferSource bufferSource = naraka$getBufferSource(renderTypeGroup);
        for (RenderType renderType : renderTypeGroup)
            bufferSource.endBatch(renderType);
    }

    @Override
    public void naraka$close() {
        for (ByteBufferBuilder bufferBuilder : naraka$byteBufferBuilders) {
            bufferBuilder.close();
        }
    }
}
