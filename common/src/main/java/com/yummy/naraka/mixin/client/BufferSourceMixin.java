package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.renderer.BufferSourceExtension;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiBufferSource.BufferSource.class)
public abstract class BufferSourceMixin implements BufferSourceExtension {
    @Unique
    private boolean naraka$disableEarlyFlush = false;

    @ModifyExpressionValue(method = "getBuffer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;canConsolidateConsecutiveGeometry()Z"))
    private boolean checkEarlyFlushDisable(boolean original) {
        return original || naraka$disableEarlyFlush;
    }

    @ModifyReturnValue(method = "getBuffer", at = @At("RETURN"))
    private VertexConsumer checkNarakaBufferSource(VertexConsumer original, @Local(argsOnly = true) RenderType renderType) {
        if (naraka$self() == Minecraft.getInstance().renderBuffers().bufferSource()) {
            return NarakaRenderBuffers.naraka$get()
                    .naraka$getBuffer(renderType, original);
        }
        return original;
    }

    @Override
    public void naraka$disableEarlyFlush() {
        naraka$disableEarlyFlush = true;
    }

    @Unique
    private MultiBufferSource.BufferSource naraka$self() {
        return (MultiBufferSource.BufferSource) (Object) this;
    }
}
