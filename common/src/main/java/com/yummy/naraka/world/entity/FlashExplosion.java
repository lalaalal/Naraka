package com.yummy.naraka.world.entity;

import com.yummy.naraka.util.interpolation.CompositeEasing;
import com.yummy.naraka.util.interpolation.EasingFunction;
import com.yummy.naraka.util.interpolation.Interpolation;
import com.yummy.naraka.util.interpolation.NarakaEasingFunctions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class FlashExplosion extends Entity {
    private static final EntityDataAccessor<CompositeEasing> SIZE_EASING = SynchedEntityData.defineId(FlashExplosion.class, NarakaEntityDataSerializers.EASING);
    private static final EntityDataAccessor<CompositeEasing> ALPHA_EASING = SynchedEntityData.defineId(FlashExplosion.class, NarakaEntityDataSerializers.EASING);

    public static final CompositeEasing DEFAULT_SIZE_EASING = CompositeEasing.builder()
            .append(0.35f, NarakaEasingFunctions.EASE_IN_OUT, 0.1f, 0f, false)
            .append(1f, NarakaEasingFunctions.EASE_OUT, 0.9f, 0.1f, false)
            .build();

    public static final CompositeEasing DEFAULT_ALPHA_EASING = CompositeEasing.builder()
            .append(0.35f, NarakaEasingFunctions.EASE_IN, false)
            .append(1f, NarakaEasingFunctions.LINEAR, true)
            .build();

    public static final CompositeEasing SHOCKWAVE_SIZE_EASING = CompositeEasing.builder()
            .append(1f, NarakaEasingFunctions.EASE_OUT, false)
            .build();

    public static final CompositeEasing SHOCKWAVE_ALPHA_EASING = CompositeEasing.builder()
            .append(1f, NarakaEasingFunctions.EASE_OUT, 0.25f, 0.75f, true)
            .build();

    private static final float LIFETIME = 120;

    public FlashExplosion(EntityType<? extends FlashExplosion> type, Level level) {
        super(type, level);
    }

    public FlashExplosion(Level level, Vec3 position) {
        this(NarakaEntityTypes.FLASH_EXPLOSION.get(), level);
        setPos(position);
    }

    public FlashExplosion(Level level, Vec3 position, CompositeEasing sizeEasing, CompositeEasing alphaEasing) {
        this(NarakaEntityTypes.FLASH_EXPLOSION.get(), level);
        setPos(position);
        entityData.set(SIZE_EASING, sizeEasing);
        entityData.set(ALPHA_EASING, alphaEasing);
    }

    public float getSize(float partialTick) {
        EasingFunction easing = entityData.get(SIZE_EASING);
        return Interpolation.interpolate((tickCount + partialTick) / LIFETIME, 0f, 35f, easing);
    }

    public int getAlpha(float partialTick) {
        EasingFunction easing = entityData.get(ALPHA_EASING);
        return (int) Interpolation.interpolate((tickCount + partialTick) / LIFETIME, 0f, 255f, easing);
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > LIFETIME)
            discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        entityData.define(SIZE_EASING, DEFAULT_SIZE_EASING)
                .define(ALPHA_EASING, DEFAULT_ALPHA_EASING);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {

    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {

    }
}
