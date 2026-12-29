package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.yummy.naraka.mixin.LivingEntityMixin;
import com.yummy.naraka.util.NarakaEntityUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends LivingEntityMixin {
    @Shadow
    public abstract boolean isUnderWater();

    public LocalPlayerMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @ModifyReturnValue(method = "isUnderWater", at = @At(value = "RETURN"))
    public boolean isUnderLiquid(boolean original) {
        if (NarakaEntityUtils.canSwimFaster(naraka$living()))
            return original || naraka$isUnderLiquid();
        return original;
    }

    @ModifyExpressionValue(method = "canStartSprinting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isFallFlying()Z"))
    private boolean allowFlySprintingWithGlidingBoost(boolean original) {
        if (NarakaEntityUtils.canBoostGlide(naraka$living()))
            return false;
        return original;
    }
}
