package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.renderer.BufferSourceExtension;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

@Mixin(MultiBufferSource.BufferSource.class)
public abstract class BufferSourceMixin implements BufferSourceExtension {
    @Unique
    private boolean naraka$disableEarlyFlush = false;

    @Unique
    private boolean naraka$alwaysFixedBufferBuilder = false;

    @Shadow
    public abstract void endBatch(RenderType renderType);

    @Shadow
    @Final
    protected BufferBuilder builder;
    @Unique
    private final Map<RenderType, BufferBuilder> naraka$fixedBuffers = new HashMap<>();

    @Inject(method = "getBuffer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;canConsolidateConsecutiveGeometry()Z"), cancellable = true)
    private void checkEarlyFlushDisable(RenderType renderType, CallbackInfoReturnable<VertexConsumer> cir, @Local @Nullable BufferBuilder bufferBuilder) {
        if (naraka$disableEarlyFlush && bufferBuilder != null) {
            cir.setReturnValue(bufferBuilder);
            cir.cancel();
        }
    }

    @ModifyReturnValue(method = "getBuffer", at = @At("RETURN"))
    private VertexConsumer checkNarakaBufferSource(VertexConsumer original, @Local(argsOnly = true) RenderType renderType) {
        if (naraka$self() == Minecraft.getInstance().renderBuffers().bufferSource()) {
            return NarakaRenderBuffers.naraka$get()
                    .naraka$getBuffer(renderType, original);
        }
        return original;
    }

    @ModifyExpressionValue(method = "getBuffer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;getBuilderRaw(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/BufferBuilder;"))
    private BufferBuilder checkFixedBuffers(BufferBuilder original, @Local(argsOnly = true) RenderType renderType) {
        if (naraka$alwaysFixedBufferBuilder && original == builder)
            return this.naraka$fixedBuffers.computeIfAbsent(renderType, key -> new BufferBuilder(renderType.bufferSize()));

        return original;
    }

    @Inject(method = "endBatch()V", at = @At("RETURN"))
    private void endFixedBuffers(CallbackInfo ci) {
        for (RenderType renderType : naraka$fixedBuffers.keySet()) {
            endBatch(renderType);
        }
    }

    @Override
    public void naraka$disableEarlyFlush() {
        naraka$disableEarlyFlush = true;
    }

    @Override
    public void naraka$alwaysFixedBufferBuilder() {
        naraka$alwaysFixedBufferBuilder = true;
    }

    @Override
    public MultiBufferSource.BufferSource naraka$self() {
        return (MultiBufferSource.BufferSource) (Object) this;
    }
}
