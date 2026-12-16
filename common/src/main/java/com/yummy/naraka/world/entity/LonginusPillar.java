package com.yummy.naraka.world.entity;

import com.yummy.naraka.util.interpolation.Interpolation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
        this(NarakaEntityTypes.LONGINUS_PILLAR.get(), level);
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
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {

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
