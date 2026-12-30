package com.yummy.naraka.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.core.component.NarakaDataComponentTypes;
import com.yummy.naraka.event.EntityEvents;
import com.yummy.naraka.util.NarakaEntityUtils;
import com.yummy.naraka.world.NarakaDimensions;
import com.yummy.naraka.world.entity.ScarfWavingData;
import com.yummy.naraka.world.entity.data.EntityDataHelper;
import com.yummy.naraka.world.entity.data.GlidingBoost;
import com.yummy.naraka.world.entity.data.LockedHealthHelper;
import com.yummy.naraka.world.entity.data.NarakaEntityDataTypes;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    @Shadow
    @Final
    private static EntityDataAccessor<Float> DATA_HEALTH_ID;

    @Shadow
    @Final
    private Map<EquipmentSlot, ItemStack> lastEquipmentItems;

    @Shadow
    public abstract float getMaxHealth();

    @Shadow
    public abstract ItemStack getItemBySlot(EquipmentSlot slot);

    @Shadow
    public abstract float getSpeed();

    @Shadow
    protected abstract void travelInWater(Vec3 input, double baseGravity, boolean isFalling, double oldY);

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @ModifyArg(
            method = "travelInWater",
            require = 1,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V")
    )
    public float increaseSpeedInLiquid(float scale) {
        if (level().dimension().equals(NarakaDimensions.NARAKA))
            return NarakaConfig.COMMON.narakaDimensionInLiquidSpeedMultiplier.getValue() * getSpeed();
        if (NarakaEntityUtils.canSwimFaster(naraka$living())) {
            float speedModifier = NarakaConfig.COMMON.fasterLiquidSwimmingSpeed.getValue();
            if (NarakaEntityUtils.canBoostGlide(naraka$living()))
                speedModifier *= 3;
            return scale * speedModifier;
        }
        return scale;
    }

    @WrapOperation(
            method = "travelInFluid(Lnet/minecraft/world/phys/Vec3;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;travelInLava(Lnet/minecraft/world/phys/Vec3;DZD)V")
    )
    public void considerLiquidAsWater(LivingEntity instance, Vec3 input, double baseGravity, boolean isFalling, double oldY, Operation<Void> original) {
        if (NarakaEntityUtils.canSwimFaster(naraka$living())) {
            travelInWater(input, baseGravity, isFalling, oldY);
        } else {
            original.call(instance, input, baseGravity, isFalling, oldY);
        }
    }

    /**
     * Using {@linkplain Float#MAX_VALUE} for damage may occur setting health as Nan!
     */
    @Inject(method = "setHealth", at = @At("HEAD"), cancellable = true)
    public void limitHealth(float health, CallbackInfo ci) {
        if (Float.isNaN(health))
            health = 0;
        health = (float) Math.min(health, getMaxHealth() - LockedHealthHelper.get(naraka$living()));
        this.entityData.set(DATA_HEALTH_ID, Math.clamp(health, 0.0F, this.getMaxHealth()));
        ci.cancel();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    public void checkScarfEquipment(CallbackInfo ci) {
        if (!EntityDataHelper.hasEntityData(naraka$living(), NarakaEntityDataTypes.SCARF_WAVING_DATA.get())) {
            ItemStack itemStack = getItemBySlot(EquipmentSlot.CHEST);
            if (itemStack.has(NarakaDataComponentTypes.HEROBRINE_SCARF.get()))
                EntityDataHelper.setEntityData(naraka$living(), NarakaEntityDataTypes.SCARF_WAVING_DATA.get(), new ScarfWavingData());
        }
    }

    @Inject(method = "updateFallFlyingMovement", at = @At("HEAD"), cancellable = true)
    private void checkScarfBoost(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        if (NarakaEntityUtils.canBoostGlide(naraka$living())) {
            Vec3 lookAngle = getLookAngle();
            float boost = GlidingBoost.get(naraka$living()).value();
            Vec3 boostMovement = movement.add(lookAngle.scale(boost));
            double maxSpeed = NarakaConfig.COMMON.maxGlidingBoostSpeed.getValue();
            if (naraka$living() instanceof LocalPlayer player && player.input.keyPresses.sprint())
                maxSpeed *= 1.5f;
            if (boostMovement.lengthSqr() > maxSpeed * maxSpeed)
                boostMovement = boostMovement.normalize().scale(maxSpeed);
            cir.cancel();
            cir.setReturnValue(boostMovement);
        }
    }

    @Unique
    protected boolean naraka$isUnderLiquid() {
        FluidState fluidState = level().getFluidState(BlockPos.containing(getEyePosition()));
        return !fluidState.isEmpty() && isInLiquid();
    }

    @Override
    public boolean isInWater() {
        if (NarakaEntityUtils.canSwimFaster(naraka$living()))
            return super.isInWater() || isInLava();
        return super.isInWater();
    }

    @Override
    public boolean isInSwimmableLiquid() {
        if (NarakaEntityUtils.canSwimFaster(naraka$living()))
            return fluidInteraction.isInFluid();
        return super.isInSwimmableLiquid();
    }

    @Override
    public void updateSwimming() {
        if (NarakaEntityUtils.canSwimFaster(naraka$living())) {
            if (isSwimming()) {
                this.setSwimming(this.isSprinting() && this.isInSwimmableLiquid() && !this.isPassenger());
            } else {
                this.setSwimming(this.isSprinting() && this.naraka$isUnderLiquid() && !this.isPassenger());
            }
        } else {
            super.updateSwimming();
        }
    }

    @Override
    public boolean isPushedByFluid() {
        if (NarakaEntityUtils.canApplyIgnoreLiquidPushing(naraka$living()))
            return false;
        return super.isPushedByFluid();
    }

    @Inject(method = "detectEquipmentUpdates", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;handleHandSwap(Ljava/util/Map;)V"))
    private void handleEquipmentChanges(CallbackInfo ci, @Local(name = "changedItems") Map<EquipmentSlot, ItemStack> changedItems) {
        for (EquipmentSlot slot : changedItems.keySet()) {
            ItemStack currentStack = changedItems.get(slot);
            ItemStack previousStack = naraka$getPreviousStack(slot);

            EntityEvents.EQUIPMENT_CHANGE.invoker().onEquipmentChange(naraka$living(), slot, previousStack, currentStack);
        }
    }

    @Unique
    private ItemStack naraka$getPreviousStack(EquipmentSlot slot) {
        return lastEquipmentItems.getOrDefault(slot, ItemStack.EMPTY);
    }

    @Unique
    protected LivingEntity naraka$living() {
        return (LivingEntity) (Object) this;
    }
}
