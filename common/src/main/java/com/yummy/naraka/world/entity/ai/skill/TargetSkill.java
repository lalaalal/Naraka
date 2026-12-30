package com.yummy.naraka.world.entity.ai.skill;

import com.yummy.naraka.util.NarakaUtils;
import com.yummy.naraka.world.entity.SkillUsingMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.function.UnaryOperator;

public abstract class TargetSkill<T extends SkillUsingMob> extends Skill<T> {
    protected TargetSkill(Identifier identifier, T mob, int duration, int cooldown, @Nullable Skill<?> linkedSkill) {
        super(identifier, mob, duration, cooldown, linkedSkill);
    }

    protected TargetSkill(Identifier identifier, T mob, int duration, int cooldown) {
        super(identifier, mob, duration, cooldown);
    }

    @Override
    protected final void skillTick(ServerLevel level) {
        LivingEntity target = mob.getTarget();
        tickAlways(level, target);
        if (target != null)
            tickWithTarget(level, target);
    }

    protected void tickAlways(ServerLevel level, @Nullable LivingEntity target) {

    }

    /**
     * Called only when the target entity is not null.
     */
    protected void tickWithTarget(ServerLevel level, LivingEntity target) {

    }

    protected void lookTarget(LivingEntity target) {
        mob.getLookControl().setLookAt(target);
    }

    protected final void rotateTowardTarget(LivingEntity target) {
        mob.lookAt(target, 180, 60);
        mob.setYBodyRot(mob.getYRot());
        mob.setYHeadRot(mob.getYRot());
    }

    protected final void moveToTarget(LivingEntity target, boolean stopOnGround, double speed) {
        moveToTarget(target, stopOnGround, deltaMovement -> deltaMovement.normalize().scale(speed));
    }

    protected void moveToTarget(LivingEntity target, boolean stopOnGround, UnaryOperator<Vec3> modifier) {
        if (mob.distanceToSqr(target) < 9 || (stopOnGround && mob.onGround())) {
            mob.setDeltaMovement(modifier.apply(Vec3.ZERO));
            return;
        }
        Vec3 deltaMovement = target.position()
                .subtract(mob.position());
        mob.setDeltaMovement(modifier.apply(deltaMovement));
    }

    protected void teleportToTarget(LivingEntity target, double distance) {
        Vec3 delta = target.getLookAngle().multiply(distance, 0, distance);
        Vec3 position = target.getEyePosition().add(delta);
        double y = target.getY() + 0.75;
        BlockPos blockPos = BlockPos.containing(position.x, y, position.z);
        if (!mob.level().getBlockState(blockPos).isAir())
            y = NarakaUtils.findAir(mob.level(), blockPos, Direction.UP).getY() + 1.75;
        mob.teleportTo(position.x, y, position.z);
        mob.level().playSound(null, mob, SoundEvents.PLAYER_TELEPORT, SoundSource.HOSTILE, 1, 1);
    }

    protected final boolean targetInRange(float distanceSquare) {
        LivingEntity target = mob.getTarget();
        return target != null && targetInRange(target, distanceSquare);
    }

    protected final boolean targetInRange(LivingEntity target, float distanceSquare) {
        return mob.distanceToSqr(target) <= distanceSquare;
    }

    protected final boolean targetOutOfRange(float distanceSquare) {
        LivingEntity target = mob.getTarget();
        return target != null && !targetInRange(distanceSquare);
    }

    protected final boolean targetOutOfRange(LivingEntity target, float distanceSquare) {
        return !targetInRange(target, distanceSquare);
    }

    /**
     * Check if the target position is in the look angle.
     *
     * @param target Target entity to check
     * @param from   Angle in radians
     * @param to     Angle in radians
     * @return true if the target position is in the look angle, otherwise false
     */
    protected final boolean targetInLookAngle(Vec3 target, float from, float to) {
        Vec3 delta = target.subtract(mob.position());
        double angle = NarakaUtils.wrapRadians(Math.atan2(delta.z, delta.x) - Math.toRadians(mob.getYRot() + 90));
        return from <= angle && angle <= to;
    }

    /**
     * Check if the target entity is in the look angle.
     *
     * @param target Target entity to check
     * @param from   Angle in radians
     * @param to     Angle in radians
     * @return true if the target entity is in the look angle, otherwise false
     */
    protected final boolean targetInLookAngle(LivingEntity target, float from, float to) {
        return targetInLookAngle(target.position(), from, to);
    }
}
