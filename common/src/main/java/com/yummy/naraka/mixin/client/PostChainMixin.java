package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.yummy.naraka.client.renderer.NarakaRenderComponentAccess;
import com.yummy.naraka.client.renderer.uniform.PostEffectUniformExtension;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PostChain.class)
public abstract class PostChainMixin {
    @Inject(method = "addPass", at = @At(value = "INVOKE", target = "Ljava/util/List;add(ILjava/lang/Object;)V"))
    public void setDynamicPostEffectId(String name, RenderTarget inTarget, RenderTarget outTarget, boolean useLinearFilter, CallbackInfoReturnable<PostPass> cir, @Local PostPass postPass) {
        ((PostEffectUniformExtension) postPass).naraka$setPostEffectId(ResourceLocation.parse(name));
    }

    @Inject(method = "getRenderTarget", at = @At("HEAD"), cancellable = true)
    private void checkRyoikiMask(String target, CallbackInfoReturnable<RenderTarget> cir) {
        if (target.equals("naraka:ryoiki_mask")) {
            RenderTarget renderTarget = NarakaRenderComponentAccess.naraka$renderTargets().ryoikiMask;
            cir.setReturnValue(renderTarget);
            cir.cancel();
        }
    }
}
