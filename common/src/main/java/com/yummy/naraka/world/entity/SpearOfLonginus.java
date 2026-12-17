package com.yummy.naraka.world.entity;

import com.yummy.naraka.world.block.NarakaBlocks;
import com.yummy.naraka.world.damagesource.NarakaDamageSources;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class SpearOfLonginus extends Spear {
    public static final Float DAMAGE = 666e16f;

    private boolean spawnPortal;

    protected SpearOfLonginus(EntityType<? extends SpearOfLonginus> entityType, Level level) {
        super(entityType, level);
        setInvulnerable(true);
        spawnPortal = false;
    }

    public SpearOfLonginus(Level level, Position position, ItemStack stack) {
        super(NarakaEntityTypes.THROWN_SPEAR_OF_LONGINUS.getConcreteValue(), level, position, stack);
        setInvulnerable(true);
        spawnPortal = false;
    }

    public SpearOfLonginus(Level level, LivingEntity owner, ItemStack stack, boolean spawnPortal) {
        super(NarakaEntityTypes.THROWN_SPEAR_OF_LONGINUS.getConcreteValue(), level, owner, stack);
        setInvulnerable(true);
        this.spawnPortal = spawnPortal;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return true;
    }

    @Override
    public boolean hasFoil() {
        return false;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (tickCount > 5) {
            super.onHitEntity(result);
            dealtDamage = true;
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (spawnPortal) {
            Direction direction = result.getDirection();
            BlockPos pos = result.getBlockPos().relative(direction);
            BlockState state = level().getBlockState(pos);
            if (state.canBeReplaced())
                level().setBlock(pos, NarakaBlocks.NARAKA_PORTAL.getConcreteValue().defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected boolean canHurtEntity(Entity entity) {
        return true;
    }

    @Override
    protected void hurtHitEntity(ServerLevel serverLevel, Entity entity) {
        DamageSource source = NarakaDamageSources.longinus(this);
        entity.hurt(source, DAMAGE);
        if (entity.isAlive())
            entity.kill();
    }

    @Override
    public Component getName() {
        return super.getName().copy()
                .withStyle(ChatFormatting.ITALIC, ChatFormatting.RED);
    }

    @Override
    public int getLoyalty() {
        if (!level().isClientSide())
            return 3;
        return 0;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (getY() < level().getMinBuildHeight() && reason.shouldDestroy()) {
            if (dealtDamage)
                return;
            dealtDamage = true;
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("SpawnPortal", spawnPortal);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        spawnPortal = input.getBoolean("SpawnPortal");
    }
}
