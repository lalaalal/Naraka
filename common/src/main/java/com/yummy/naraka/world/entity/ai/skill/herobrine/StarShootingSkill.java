package com.yummy.naraka.world.entity.ai.skill.herobrine;

import com.yummy.naraka.sounds.NarakaSoundEvents;
import com.yummy.naraka.util.NarakaUtils;
import com.yummy.naraka.util.interpolation.QuadraticBezier;
import com.yummy.naraka.world.entity.AbstractHerobrine;
import com.yummy.naraka.world.entity.CorruptedStar;
import com.yummy.naraka.world.entity.Herobrine;
import com.yummy.naraka.world.entity.ai.skill.ComboSkill;
import com.yummy.naraka.world.entity.ai.skill.Skill;
import com.yummy.naraka.world.entity.animation.HerobrineAnimationLocations;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class StarShootingSkill extends ComboSkill<Herobrine> {
    public static final ResourceLocation LOCATION = createLocation("final_herobrine.star_shooting");

    private final List<CorruptedStar> corruptedStars = new ArrayList<>();
    private final List<CorruptedStar> followingStars = new ArrayList<>();

    public StarShootingSkill(Herobrine mob, Skill<?> nextSkill) {
        super(LOCATION, mob, 80, 600, 0.5f, 75, nextSkill);
    }

    @Override
    public void prepare() {
        super.prepare();
        corruptedStars.clear();
        followingStars.clear();
    }

    @Override
    public boolean canUse(ServerLevel level) {
        return targetOutOfRange(7 * 7);
    }

    @Override
    protected void tickWithTarget(ServerLevel level, LivingEntity target) {
        lookTarget(target);
        rotateTowardTarget(target);
        runBetween(0, 9, () -> spawnCorruptedStar(level, target, 10, 15, 11, false));
        runBetween(0, 6, () -> spawnCorruptedStar(level, target, 5, 12, 14, false));
        runBetween(6, 9, () -> spawnCorruptedStar(level, target, 3, 12, 14, true));
        runBetween(30, 55, () -> followTargetPosition(target));
        runAt(55, this::stopFollowingTarget);
        run(at(55) && !followingStars.isEmpty(), () -> shootCorruptedStars(followingStars, 0.75f, 3));
        run(after(56) && tickCount % 2 == 0 && !corruptedStars.isEmpty(), () -> shootCorruptedStars(corruptedStars, 0.35f, 2));

        runAt(15, () -> hurtOnSpinning(level));
    }

    private void hurtOnSpinning(ServerLevel level) {
        if (mob.getCurrentAnimation().equals(HerobrineAnimationLocations.STAR_SHOOTING_2)) {
            hurtEntities(level, AbstractHerobrine::isNotHerobrine, 4);
            NarakaSoundEvents.playHerobrineSwingSound(level, mob.position());
        }
    }

    private void spawnCorruptedStar(ServerLevel level, LivingEntity target, int count, float radius, float height, boolean followTarget) {
        int index = tickCount;
        float yRot = (float) Math.toRadians(90 - mob.getYRot());
        float angle = Mth.TWO_PI / count * index + level.getRandom().nextFloat() * Mth.TWO_PI / count;
        float middleAngle = level.getRandom().nextFloat() * Mth.TWO_PI;
        float middleX = Mth.cos(middleAngle) * radius * 0.75f + level.getRandom().nextFloat() - 0.5f;
        float middleY = mob.getEyeHeight() + level.getRandom().nextFloat();
        float middleZ = Mth.sin(middleAngle) * radius * 0.75f + level.getRandom().nextFloat() - 0.5f;

        float targetX = Mth.cos(angle) * radius + level.getRandom().nextFloat();
        float targetY = height + level.getRandom().nextFloat() - 0.5f;
        float targetZ = Mth.sin(angle) * radius + level.getRandom().nextFloat();
        QuadraticBezier bezier = QuadraticBezier.fromZero(
                new Vec3(middleX, middleY, middleZ),
                new Vec3(targetX, targetY, targetZ)
        ).rotated(yRot);
        CorruptedStar corruptedStar = new CorruptedStar(level, mob, mob.getEyePosition(), bezier);
        corruptedStar.setVerticalShine(corruptedStar.getRandom().nextDouble() < 0.4);
        if (followTarget) {
            followingStars.add(corruptedStar);
            corruptedStar.setFollowingTarget(target);
        } else {
            corruptedStars.add(corruptedStar);
            determineTargetPositions(level, corruptedStar, corruptedStar.position().add(bezier.v3()));
        }

        level.addFreshEntity(corruptedStar);
        level.playSound(null, mob, SoundEvents.IRON_GOLEM_DEATH, SoundSource.HOSTILE, 3f, 1.9f);
        level.playSound(null, mob, SoundEvents.IRON_GOLEM_DEATH, SoundSource.HOSTILE, 3f, 2);
    }

    private void followTargetPosition(LivingEntity target) {
        for (CorruptedStar corruptedStar : followingStars)
            corruptedStar.setTargetPosition(target.position());
    }

    private void determineTargetPositions(ServerLevel level, CorruptedStar corruptedStar, Vec3 position) {
        double x = position.x() + corruptedStar.getRandom().nextFloat() * 16 - 8;
        double z = position.z() + corruptedStar.getRandom().nextFloat() * 16 - 8;
        double y = NarakaUtils.findFloor(level, BlockPos.containing(x, mob.getY(), z)).getY() + 1;

        Vec3 targetPosition = new Vec3(x, y, z);
        corruptedStar.setTargetPosition(targetPosition);
    }

    private void stopFollowingTarget() {
        for (CorruptedStar followingStar : followingStars) {
            followingStar.removeFollowingTarget();
        }
    }

    private void shootCorruptedStars(List<CorruptedStar> stars, float velocity, int repeat) {
        for (int i = 0; i < repeat && !stars.isEmpty(); i++) {
            int randomIndex = mob.getRandom().nextInt(stars.size());
            CorruptedStar corruptedStar = stars.remove(randomIndex);
            shootCorruptedStar(corruptedStar, velocity);
        }
    }

    private void shootCorruptedStar(CorruptedStar corruptedStar, float velocity) {
        Vec3 targetPosition = corruptedStar.getTargetPosition();
        Vec3 direction = targetPosition.subtract(corruptedStar.position())
                .normalize();
        corruptedStar.shoot(direction.x, direction.y, direction.z, velocity, 0);
    }

    @Override
    protected void onHurtEntity(ServerLevel level, LivingEntity target) {
        mob.stigmatizeEntity(level, target);
    }

    @Override
    public void interrupt() {
        shootCorruptedStars(corruptedStars, 0.75f, corruptedStars.size());
        shootCorruptedStars(followingStars, 0.35f, followingStars.size());
    }

    @Override
    protected float calculateDamage(LivingEntity target) {
        return mob.getAttackDamage();
    }
}
