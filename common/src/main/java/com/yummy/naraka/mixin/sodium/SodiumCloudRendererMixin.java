package com.yummy.naraka.mixin.sodium;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.config.NarakaConfig;
import net.caffeinemc.mods.sodium.client.render.immediate.CloudRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CloudRenderer.class)
public abstract class SodiumCloudRendererMixin {
    @ModifyVariable(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;x()D"), name = "cloudTime")
    private double modifyCloudSpeed(double cloudTime) {
        if (NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue())
            return cloudTime * NarakaConfig.CLIENT.herobrineSkyCloudSpeed.getValue();
        return cloudTime;
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getCloudColor(F)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 modifyCloudColor(Vec3 original) {
        if (NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue())
            return new Vec3(0.5, 0.5, 0.5);
        return original;
    }

}
