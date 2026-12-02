package com.yummy.naraka.mixin.iris;

import com.yummy.naraka.client.util.NarakaRenderUtils;
import net.irisshaders.iris.pathways.HandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandRenderer.class)
public abstract class IrisHandRendererMixin {
    @Inject(method = "endRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V"), require = 0)
    private void endNarakaBatch(CallbackInfo ci) {
        NarakaRenderUtils.endNarakaBatchesForHand();
    }
}
