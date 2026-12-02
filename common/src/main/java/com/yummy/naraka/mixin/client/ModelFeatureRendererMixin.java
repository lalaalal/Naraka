package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Map;

@Mixin(ModelFeatureRenderer.class)
public abstract class ModelFeatureRendererMixin {
    @ModifyExpressionValue(method = "renderBatch", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;getBuffer(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer useNarakaRenderBufferForSolid(VertexConsumer original, @Local Map.Entry<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> entry) {
        return NarakaRenderBuffers.naraka$get().naraka$getBuffer(entry.getKey(), original);
    }

    @ModifyExpressionValue(method = "renderTranslucents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;getBuffer(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer useNarakaRenderBufferForTranslucent(VertexConsumer original, @Local(name = "submit") SubmitNodeStorage.TranslucentModelSubmit<?> submit) {
        return NarakaRenderBuffers.naraka$get().naraka$getBuffer(submit.renderType(), original);
    }
}
