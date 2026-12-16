package com.yummy.naraka.mixin.client;

import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import com.yummy.naraka.client.util.IrisCompat;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemInHandRenderer.class, priority = 2000)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"))
    private void onRenderingHandStart(CallbackInfo ci) {
        IrisCompat.renderingHand = true;
    }

    @Inject(method = "renderHandsWithItems", at = @At("RETURN"))
    private void onRenderingHandEnd(CallbackInfo ci) {
        IrisCompat.renderingHand = false;
        NarakaRenderBuffers.naraka$get()
                .naraka$getHandBuffer().endBatch();
    }
}
