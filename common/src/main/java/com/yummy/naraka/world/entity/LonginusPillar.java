package com.yummy.naraka.world.entity;

import com.yummy.naraka.util.interpolation.Interpolation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LonginusPillar extends Entity {
    private static final int LIFETIME = 50;
    private final float initialSize = 1f;
    private float size = initialSize;
    private float prevSize = initialSize;

    protected LonginusPillar(EntityType<? extends LonginusPillar> type, Level level) {
        super(type, level);
    }

    public LonginusPillar(Level level, Vec3 position) {
        this(NarakaEntityTypes.LONGINUS_PILLAR.getConcreteValue(), level);
        setPos(position);
    }

    @Override
    public void tick() {
        super.tick();
        prevSize = size;

        if (size <= 0)
            discard();
        if (tickCount > LIFETIME) {
            float t = (tickCount - LIFETIME) / 20f;
            size = Interpolation.FLOAT_EASE_IN.apply(t, initialSize, 0);
        }
    }

    public float getSize(float partialTick) {
        return Mth.lerp(partialTick, prevSize, size);
    }

    @Override
    protected void defineSynchedData() {

    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {

    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {

    }
}
