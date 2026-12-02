package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderBuffers.class)
public abstract class RenderBuffersMixin implements NarakaRenderBuffers {
    @SuppressWarnings("NotNullFieldNotInitialized")
    @Unique
    private MultiBufferSource.BufferSource naraka$ryoikiMask;

    @SuppressWarnings("NotNullFieldNotInitialized")
    @Unique
    private MultiBufferSource.BufferSource naraka$bloomMask;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initializeNarakaBuffers(int maxSectionBuilders, CallbackInfo ci) {
        this.naraka$ryoikiMask = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
        this.naraka$bloomMask = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
    }

    @Override
    public MultiBufferSource.BufferSource naraka$getRyoikiMask() {
        return naraka$ryoikiMask;
    }

    @Override
    public MultiBufferSource.BufferSource naraka$getBloomMask() {
        return naraka$bloomMask;
    }
}
