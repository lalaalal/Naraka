package com.yummy.naraka.world.entity.data;

import com.yummy.naraka.tags.NarakaEntityTypeTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

public final class StunHelper {
    public static void holdEntity(LivingEntity livingEntity) {
        if (livingEntity instanceof Mob mob)
            mob.setNoAi(true);
    }

    public static void releaseEntity(LivingEntity livingEntity) {
        if (livingEntity instanceof Mob mob)
            mob.setNoAi(false);
    }

    public static boolean isStun(LivingEntity livingEntity) {
        return EntityDataHelper.getRawEntityData(livingEntity, NarakaEntityDataTypes.STUN_TICK.get()) > 0;
    }

    /**
     * Block entity moving, jumping, using item, attacking for duration
     *
     * @param livingEntity Target entity to stun
     * @param duration     Stun duration
     */
    public static void stunEntity(LivingEntity livingEntity, int duration) {
        stunEntity(livingEntity, duration, false);
    }

    public static void stunEntity(LivingEntity livingEntity, int duration, boolean update) {
        if (livingEntity.is(NarakaEntityTypeTags.STUN_IMMUNE) || duration == 0)
            return;

        int previousStunTick = EntityDataHelper.getRawEntityData(livingEntity, NarakaEntityDataTypes.STUN_TICK.get());
        if (previousStunTick > duration || (previousStunTick > 0 && !update))
            return;

        holdEntity(livingEntity);
        livingEntity.stopUsingItem();
        EntityDataHelper.setEntityData(livingEntity, NarakaEntityDataTypes.STUN_TICK.get(), duration);
    }

    public static void serverTickStun(ServerLevel level, LivingEntity livingEntity, int stunTick) {
        if (stunTick > 0) {
            EntityDataHelper.setEntityData(livingEntity, NarakaEntityDataTypes.STUN_TICK.get(), stunTick - 1);
        } else {
            EntityDataHelper.removeEntityData(livingEntity, NarakaEntityDataTypes.STUN_TICK.get());
            releaseEntity(livingEntity);
        }
    }

    public static void clientTickStun(Level level, LivingEntity livingEntity, int stunTick) {
        if (livingEntity.tickCount % 2 == 0) {
            double width = livingEntity.getBbWidth();
            double x = livingEntity.getX() + Math.cos(livingEntity.tickCount * 0.5) * width * 0.5;
            double z = livingEntity.getZ() + Math.sin(livingEntity.tickCount * 0.5) * width * 0.5;
            double y = livingEntity.getBoundingBox().maxY + 0.25;
            livingEntity.level().addParticle(ParticleTypes.FIREWORK, x, y, z, 0, 0, 0);
        }
    }
}
