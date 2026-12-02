package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Map;

@Mixin(CustomFeatureRenderer.class)
public abstract class CustomFeatureRendererMixin {
    @ModifyExpressionValue(method = "renderSolid", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;getBuffer(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer useNarakaRenderBufferForSolid(VertexConsumer original, @Local(name = "entry") Map.Entry<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> entry) {
        return NarakaRenderBuffers.naraka$get().naraka$getBuffer(entry.getKey(), original);
    }

    @ModifyExpressionValue(method = "renderTranslucent", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;getBuffer(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer useNarakaRenderBufferForTranslucent(VertexConsumer original, @Local(name = "entry") Map.Entry<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> entry) {
        return NarakaRenderBuffers.naraka$get().naraka$getBuffer(entry.getKey(), original);
    }
}
