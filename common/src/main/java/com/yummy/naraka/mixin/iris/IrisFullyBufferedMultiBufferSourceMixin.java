package com.yummy.naraka.mixin.iris;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import net.irisshaders.batchedentityrendering.impl.FullyBufferedMultiBufferSource;
import net.irisshaders.iris.layer.OuterWrappedRenderType;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FullyBufferedMultiBufferSource.class)
public abstract class IrisFullyBufferedMultiBufferSourceMixin {
    @ModifyReturnValue(method = "getBuffer", at = @At("RETURN"))
    private VertexConsumer checkNarakaBufferSource(VertexConsumer original, @Local(argsOnly = true) RenderType renderType) {
        if (renderType instanceof OuterWrappedRenderType outerWrappedRenderType)
            return NarakaRenderBuffers.naraka$get().naraka$getBuffer(outerWrappedRenderType.unwrap(), original);
        return NarakaRenderBuffers.naraka$get().naraka$getBuffer(renderType, original);
    }
}
