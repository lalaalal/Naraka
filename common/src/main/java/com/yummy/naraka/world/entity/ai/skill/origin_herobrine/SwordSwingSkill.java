package com.yummy.naraka.world.entity.ai.skill.origin_herobrine;

import com.mojang.math.Axis;
import com.yummy.naraka.core.posteffects.ChromaticAberrationConfig;
import com.yummy.naraka.core.posteffects.NarakaPostEffects;
import com.yummy.naraka.network.NetworkManager;
import com.yummy.naraka.network.packet.NarakaClientboundEventPacket;
import com.yummy.naraka.network.packet.PostEffectConfigPacket;
import com.yummy.naraka.network.packet.SoundControlPacket;
import com.yummy.naraka.util.NarakaSkillUtils;
import com.yummy.naraka.util.NarakaUtils;
import com.yummy.naraka.util.interpolation.NarakaEasingFunctions;
import com.yummy.naraka.world.damagesource.NarakaDamageSources;
import com.yummy.naraka.world.entity.NarakaSword;
import com.yummy.naraka.world.entity.OriginHerobrine;
import com.yummy.naraka.world.entity.ai.skill.AttackSkill;
import com.yummy.naraka.world.entity.animation.HerobrineAnimationLocations;
import com.yummy.naraka.world.entity.data.DynamicPostEffectHelper;
import com.yummy.naraka.world.entity.motion.MotionTypes;
import com.yummy.naraka.world.item.SoulType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

public class SwordSwingSkill extends AttackSkill<OriginHerobrine> {
    public static final ResourceLocation LOCATION = createLocation("origin_herobrine.sword_swing");

    private static final float HALF_ANGLE = Mth.HALF_PI * 0.125f;

    @Nullable
    private NarakaSword narakaSword;

    public SwordSwingSkill(OriginHerobrine mob) {
        super(LOCATION, mob, 160, 0);
    }

    @Override
    public void prepare() {
        super.prepare();
        narakaSword = null;
    }

    @Override
    protected float calculateDamage(LivingEntity target) {
        if (mob.getSoulStack() >= 8)
            return target.getMaxHealth();
        return Math.max(8, (mob.getSoulStack() + 1) * 0.2f * target.getMaxHealth());
    }

    @Override
    protected DamageSource getDamageSource() {
        if (mob.getSoulStack() > 0)
            return NarakaDamageSources.soulAttack(mob);
        return super.getDamageSource();
    }

    @Override
    public boolean canUse(ServerLevel level) {
        return false;
    }

    @Override
    protected void onFirstTick(ServerLevel level) {
        Vec3 position = NarakaUtils.horizontalVec3(mob.getLookAngle())
                .scale(10)
                .add(mob.position().add(0, -10, 0));
        narakaSword = new NarakaSword(level, position, SoulType.NONE);
        narakaSword.setScale(5);
        level.addFreshEntity(narakaSword);
        narakaSword.setRotation(Axis.YN.rotationDegrees(mob.getYRot() - 90)
                .rotateX(Mth.PI));
    }

    @Override
    protected void tickAlways(ServerLevel level, @Nullable LivingEntity target) {
        if (narakaSword != null) {
            runAt(10, () -> {
                level.playSound(null, mob.blockPosition(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.HOSTILE, 3, 1.25f);
            });
            runAt(5, () -> narakaSword.setMotion(getMotionIdentifier()));
            runBetween(5, 26, () -> narakaSword.setAlpha((tickCount - 5) / 20f));
            runBetween(110, 141, () -> narakaSword.setAlpha(1 - (tickCount - 110) / 30f));

            run(at(70), () -> {
                level.playSound(null, mob.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 5, 1);
                level.playSound(null, mob.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 5.0F, 0.5F + mob.getRandom().nextFloat() * 0.2F);
            });
            runAt(97, () -> {
                level.playSound(null, mob.blockPosition(), SoundEvents.ENDER_EYE_DEATH, SoundSource.HOSTILE, 5, 0.24f);
                level.playSound(null, mob.blockPosition(), SoundEvents.ENDER_EYE_DEATH, SoundSource.HOSTILE, 10, 0.55f);
            });
            runAt(90, () -> {
                NetworkManager.clientbound().send(mob.players(), SoundControlPacket.decrease(SoundSource.MUSIC, 20, NarakaEasingFunctions.EASE_OUT));
            });

            runAt(110, () -> {
                hurtEntities(level, this::selectTarget, 50);
                mob.removeProtection(mob.getSoulStack());
                mob.resetAbsorbedSouls();
            });

            runAt(110, () -> {
                DynamicPostEffectHelper.addDynamicPostEffects(mob.players(), NarakaPostEffects.MONOCHROME, NarakaPostEffects.CHROMATIC_ABERRATION);
                CustomPacketPayload packet = new NarakaClientboundEventPacket(NarakaClientboundEventPacket.Event.SHAKE_CAMERA);
                NetworkManager.clientbound().send(mob.players(), new PostEffectConfigPacket(ChromaticAberrationConfig.DEFAULT));
                NetworkManager.clientbound().send(mob.players(), packet);
                NarakaSkillUtils.shockwaveBlocks(level, mob.players(), mob.blockPosition(), 16,
                        NarakaUtils.CIRCLE,
                        () -> new Vec3(0, mob.getRandom().nextDouble() * 0.3, 0)
                );
                level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 10000.0F, 0.8F + mob.getRandom().nextFloat() * 0.2F);
                level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 5.0F, 0.5F + mob.getRandom().nextFloat() * 0.2F);
            });
            runAt(120, () -> DynamicPostEffectHelper.removeDynamicPostEffects(mob.players(), NarakaPostEffects.MONOCHROME));
            run(between(110, 125), () -> {
                CustomPacketPayload packet = new NarakaClientboundEventPacket(NarakaClientboundEventPacket.Event.SHAKE_CAMERA);
                NetworkManager.clientbound().send(mob.players(), packet);
                int waveTick = tickCount - 105;
                floatLine(level, 3, waveTick,
                        () -> new Vec3(0, mob.getRandom().nextDouble() * waveTick * 0.05 * 0.5 + 0.5, 0)
                );
            });

            runAt(110, () -> {
                level.playSound(null, mob.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 5.0F, 0.25f);
                level.playSound(null, mob.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 1.5f, 1.2f);
                level.playSound(null, mob.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 3f, 2);
                level.playSound(null, mob.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 5.0F, 0.25f);
                level.playSound(null, mob.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F, 0.2f);
                level.playSound(null, mob.blockPosition(), SoundEvents.WARDEN_DEATH, SoundSource.HOSTILE, 3.0F, 0.473f + 0.632f);
            });

            runAt(150, () -> {
                NetworkManager.clientbound().send(mob.players(), SoundControlPacket.increase(SoundSource.MUSIC, 20, NarakaEasingFunctions.LINEAR));
            });
        }
    }

    private void floatLine(ServerLevel level, int radius, int waveTick, Supplier<Vec3> movement) {
        BiPredicate<BlockPos, Integer> predicate = (blockPos, r) -> {
            BlockPos actualPosition = mob.blockPosition().offset(blockPos);
            return targetInLookAngle(new Vec3(actualPosition.getX() + 0.5, mob.getY(), actualPosition.getZ() + 0.5), -HALF_ANGLE, HALF_ANGLE)
                    && NarakaUtils.CIRCLE_OUTLINE.test(blockPos, r);
        };
        NarakaSkillUtils.shockwaveBlocks(level, mob.players(), mob.blockPosition(), radius + waveTick, predicate, movement);
    }

    private boolean selectTarget(LivingEntity target) {
        return target != mob;
    }

    private ResourceLocation getMotionIdentifier() {
        if (mob.getCurrentAnimation().equals(HerobrineAnimationLocations.SWORD_ATTACK_SPIN))
            return MotionTypes.SWORD_SWING;
        return MotionTypes.SWORD_STRIKE;
    }

    @Override
    protected void onLastTick(ServerLevel level) {
        if (narakaSword != null)
            narakaSword.discard();
        DynamicPostEffectHelper.removeDynamicPostEffects(mob.players(), NarakaPostEffects.CHROMATIC_ABERRATION);
    }

    @Override
    public void interrupt() {
        if (narakaSword != null)
            narakaSword.discard();
        DynamicPostEffectHelper.removeDynamicPostEffects(mob.players(), NarakaPostEffects.MONOCHROME, NarakaPostEffects.CHROMATIC_ABERRATION);
        NetworkManager.clientbound().send(mob.players(), SoundControlPacket.increase(SoundSource.MUSIC, 10, NarakaEasingFunctions.LINEAR));
    }
}
