package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.client.renderer.NarakaSkyRenderer;
import com.yummy.naraka.client.util.IrisCompat;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
    public void replaceMoon(RenderPass renderPass, MoonPhase moonPhase, float rainBrightness, PoseStack poseStack, CallbackInfo ci) {
        if (NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue() && IrisCompat.isShaderPackInUse()) {
            NarakaSkyRenderer.getInstance()
                    .renderEclipse(renderPass, poseStack);
            ci.cancel();
        }
    }
}
