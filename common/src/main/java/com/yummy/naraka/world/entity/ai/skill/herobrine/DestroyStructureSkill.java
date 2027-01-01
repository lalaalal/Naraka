package com.yummy.naraka.world.entity.ai.skill.herobrine;

import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.core.particles.NarakaFlameParticleOption;
import com.yummy.naraka.core.posteffects.ChromaticAberrationConfig;
import com.yummy.naraka.core.posteffects.GlitchConfig;
import com.yummy.naraka.util.NarakaSkillUtils;
import com.yummy.naraka.util.NarakaUtils;
import com.yummy.naraka.world.entity.AbstractHerobrine;
import com.yummy.naraka.world.entity.FlashExplosion;
import com.yummy.naraka.world.entity.Herobrine;
import com.yummy.naraka.world.entity.LonginusPillar;
import com.yummy.naraka.world.entity.ai.skill.AttackSkill;
import com.yummy.naraka.world.entity.ai.skill.Skill;
import com.yummy.naraka.world.entity.animation.HerobrineAnimationIdentifiers;
import com.yummy.naraka.world.entity.data.DynamicPostEffectHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class DestroyStructureSkill extends AttackSkill<Herobrine> {
    public static final Identifier LOCATION = skillIdentifier("herobrine.destroy_structure");
    private static final int SPHERE_RADIUS = 10;
    private static final int DESTROY_START_TICK = 110;
    private static final int FLOOR_DESTROY_START_TICK = DESTROY_START_TICK + 5;
    private static final int FLOOR_DESTROY_END_TICK = FLOOR_DESTROY_START_TICK + 17;
    private static final int FLOOR_DESTROY_BASE_RADIUS = 25;

    private final List<BlockPos> positions = new ArrayList<>();
    private int radius = 40;
    private int destroyCount = 5;

    public DestroyStructureSkill(Herobrine mob) {
        super(LOCATION, mob, 280, Integer.MAX_VALUE);
    }

    @Override
    public void prepare() {
        super.prepare();
        radius = 40;
        destroyCount = 5;
    }

    @Override
    public boolean canUse(ServerLevel level) {
        return false;
    }

    @Override
    protected void tickAlways(ServerLevel level, @Nullable LivingEntity target) {
        runAt(25, () -> mob.playStaticAnimation(HerobrineAnimationIdentifiers.PREPARE_PHASE_3, 95, false, true));

        runAt(70, () -> level.addFreshEntity(new FlashExplosion(level, mob.getEyePosition())));
        runAt(80, () -> mob.setNoGravity(true));
        runAt(87, () -> mob.setDeltaMovement(0, 0.6, 0));
        runBetween(85, 100, () -> reduceSpeed(0.75));

        runAt(95, () -> {
            for (ServerPlayer player : mob.players())
                DynamicPostEffectHelper.add(player, ChromaticAberrationConfig.DEFAULT);
            level.addFreshEntity(new FlashExplosion(level, mob.getEyePosition(), FlashExplosion.SHOCKWAVE_SIZE_EASING, FlashExplosion.SHOCKWAVE_ALPHA_EASING));
            level.addFreshEntity(new LonginusPillar(level, mob.position()));
            level.playSound(null, mob, SoundEvents.END_PORTAL_SPAWN, SoundSource.AMBIENT, 5000, 1);
            mob.startHerobrineSky();
            mob.fixTimeAndWeather(level);
        });

        runAt(110, () -> DynamicPostEffectHelper.add(mob.players(), GlitchConfig.ENTER_PHASE3));

        runAt(160, this::startPhase3);
        runAt(240, () -> hurtEntities(level, this::checkTarget, 5));
        runAt(240, () -> mob.setDeltaMovement(0, -0.5, 0));
        runAfter(240, () -> reduceSpeed(0.75));
        run(canDestroyStructure(), () -> destroyStructure(level));
        run(between(FLOOR_DESTROY_START_TICK, FLOOR_DESTROY_END_TICK) && canDestroyStructure(), () -> destroyFloor(level));
    }

    @Override
    protected void tickWithTarget(ServerLevel level, LivingEntity target) {
        runAt(120, () -> {
            rotateTowardTarget(target);
        });
        runAfter(220, () -> lookTarget(target));
    }

    private boolean checkTarget(LivingEntity target) {
        return targetInLookAngle(target, -Mth.HALF_PI, Mth.HALF_PI) && AbstractHerobrine.isNotHerobrine(target);
    }

    private boolean canDestroyStructure() {
        return after(DESTROY_START_TICK) && radius < 95 && mob.hasSpawnPosition();
    }

    private void destroyStructure(ServerLevel level) {
        if (positions.isEmpty()) {
            radius += 5;
            determinePositions(level);
            destroyCount = Math.min(destroyCount + 15, NarakaConfig.COMMON.destroyingSanctuarySpeed.getValue());
        } else {
            for (int i = 0; i < destroyCount; i++) {
                int randomIndex = mob.getRandom().nextInt(positions.size());
                BlockPos pos = positions.get(randomIndex);
                positions.remove(pos);

                destroySphere(level, pos);

                if (positions.isEmpty())
                    break;
            }
        }
    }

    private void destroyFloor(ServerLevel level) {
        if (tickCount % 2 == 1)
            return;
        int currentRadius = (tickCount - FLOOR_DESTROY_START_TICK) / 2 + FLOOR_DESTROY_BASE_RADIUS;

        BlockPos base = NarakaUtils.findFloor(level, mob.blockPosition());
        NarakaUtils.square(base, currentRadius, NarakaUtils.CIRCLE_OUTLINE, blockPos -> {
            if ((base.getX() - 2 < blockPos.getX() && blockPos.getX() < base.getX() + 2) || (base.getZ() - 2 < blockPos.getZ() && blockPos.getZ() < base.getZ() + 2))
                return;
            BlockPos current = blockPos;
            BlockState state = level.getBlockState(blockPos);
            while (state.is(Blocks.CALCITE)) {
                current = current.below();
                state = level.getBlockState(current);
            }
            BlockPos floor = NarakaUtils.findFloor(level, current);
            state = level.getBlockState(floor);
            if (state.is(Blocks.BLACKSTONE)) {
                for (int i = 0; i < 17; i++) {
                    level.setBlock(floor.below(i), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        });
    }

    @Override
    protected void hurtEntities(ServerLevel level, Predicate<LivingEntity> predicate, double size) {
        super.hurtEntities(level, predicate, size);
        NarakaSkillUtils.sendCircleParticle(level, mob.position(), NarakaFlameParticleOption.GOD_BLOOD, size);
    }

    @Override
    protected void onHurtEntity(ServerLevel level, LivingEntity target) {
        mob.stigmatizeEntity(level, target);
        level.playSound(null, mob.blockPosition(), SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.HOSTILE, 1, 1);
    }

    protected void startPhase3() {
        mob.sendMusic(3);
        mob.setFinalModel(true);
        mob.playStaticAnimation(HerobrineAnimationIdentifiers.ENTER_PHASE_3, 120, false, true);
        Skill<?> stormSkill = mob.getSkillManager().getSkill(StormSkill.LOCATION);
        if (stormSkill != null)
            stormSkill.setCooldown();
    }

    private void determinePositions(ServerLevel level) {
        int yCount = radius / SPHERE_RADIUS;
        BlockPos floor = NarakaUtils.findFloor(level, mob.blockPosition());
        for (int height = 0; height < yCount; height++) {
            double ratio = (1 - height / (double) yCount);
            int radius = (int) (this.radius * ratio);
            int y = 15 + height * SPHERE_RADIUS + floor.getY() + 1;

            float circumference = Mth.TWO_PI * radius;
            int n = (int) circumference / SPHERE_RADIUS;
            float angle = Mth.TWO_PI / n;
            float tolerance = 20 * Mth.DEG_TO_RAD;
            for (int t = 0; t < n; t++) {
                float currentAngle = angle * t;
                float mod = currentAngle % Mth.HALF_PI;

                if (radius < 55 || mod <= tolerance || mod >= Mth.HALF_PI - tolerance) {
                    int x = (int) (Mth.cos(currentAngle) * radius) + mob.getBlockX();
                    int z = (int) (Mth.sin(currentAngle) * radius) + mob.getBlockZ();
                    positions.add(new BlockPos(x, y, z));
                }
            }
        }
    }

    private void destroySphere(ServerLevel level, BlockPos pos) {
        BlockPos start = new BlockPos(pos.getX() - SPHERE_RADIUS, pos.getY() - SPHERE_RADIUS, pos.getZ() - SPHERE_RADIUS);
        BlockPos end = new BlockPos(pos.getX() + SPHERE_RADIUS, pos.getY() + SPHERE_RADIUS, pos.getZ() + SPHERE_RADIUS);
        BoundingBox box = BoundingBox.fromCorners(start, end);
        NarakaUtils.sphere(box, 1, blockPos -> {
            if (!level.getBlockState(blockPos).isAir()) {
                level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        });
    }

    @Override
    protected float calculateDamage(LivingEntity target) {
        return mob.getAttackDamage();
    }
}
