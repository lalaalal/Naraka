package com.yummy.naraka.world.entity.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.core.posteffects.NarakaDynamicPostEffects;
import com.yummy.naraka.core.registries.HolderProxy;
import com.yummy.naraka.core.registries.NarakaRegistries;
import com.yummy.naraka.core.registries.RegistryProxy;
import com.yummy.naraka.init.NarakaInitializer;
import com.yummy.naraka.world.damagesource.NarakaDamageSources;
import com.yummy.naraka.world.entity.BeamEffect;
import com.yummy.naraka.world.entity.MotionEntity;
import com.yummy.naraka.world.entity.ScarfWavingData;
import com.yummy.naraka.world.item.equipmentset.EquipmentSetGroup;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;

public class NarakaEntityDataTypes {
    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<Stigma, LivingEntity>> STIGMA = register(
            "stigma", EntityDataType.living(Stigma.CODEC)
                    .networkSynchronized(Stigma.STREAM_CODEC)
                    .defaultValue(Stigma.ZERO)
                    .serverTicker(StigmaHelper::tick)
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<Integer, LivingEntity>> DEATH_COUNT = register(
            "death_count", EntityDataType.living(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
                    .defaultValue(-1)
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<Double, LivingEntity>> LOCKED_HEALTH = register(
            "locked_health", EntityDataType.living(Codec.DOUBLE)
                    .networkSynchronized(ByteBufCodecs.DOUBLE)
                    .defaultValue(0.0)
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<Integer, LivingEntity>> PURIFIED_SOUL_FIRE_TICK = register(
            "purified_soul_fire_tick", EntityDataType.living(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
                    .defaultValue(0)
                    .serverTicker(NarakaEntityDataTypes::tickPurifiedSoulFire)
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<ScarfWavingData, LivingEntity>> SCARF_WAVING_DATA = register(
            "scarf_waving_data", EntityDataType.living(MapCodec.unitCodec(ScarfWavingData::new))
                    .defaultValue(ScarfWavingData::new)
                    .clientTicker(NarakaEntityDataTypes::tickScarfWavingData)
                    .noSave()
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<List<BeamEffect>, Entity>> BEAM_EFFECTS = register(
            "beam_effects", EntityDataType.common(BeamEffect.CODEC.listOf())
                    .networkSynchronized(BeamEffect.STREAM_CODEC.apply(ByteBufCodecs.list()))
                    .defaultValue(List.of())
                    .clientTicker(NarakaEntityDataTypes::tickBeamEffects)
                    .noSave()
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<Boolean, Entity>> KEEP_UNFROZEN = register(
            "keep_unfrozen", EntityDataType.common(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .defaultValue(false)
                    .noSave()
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<Integer, LivingEntity>> STUN_TICK = register(
            "stun_tick", EntityDataType.living(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT)
                    .defaultValue(0)
                    .clientTicker(StunHelper::clientTickStun)
                    .serverTicker(StunHelper::serverTickStun)
                    .noSave()
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<MotionData, MotionEntity>> MOTION_DATA = register(
            "motion_data", EntityDataType.builder(MotionData.CODEC, MotionEntity.class)
                    .networkSynchronized(MotionData.STREAM_CODEC)
                    .defaultValue(MotionData.DEFAULT)
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<EquipmentSetGroup, LivingEntity>> ACTIVE_EQUIPMENT_SET_GROUP = register(
            "active_equipment_set_group", EntityDataType.living(EquipmentSetGroup.CODEC)
                    .networkSynchronized(EquipmentSetGroup.STREAM_CODEC)
                    .defaultValue(EquipmentSetGroup.EMPTY)
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<GlidingBoost, LivingEntity>> GLIDING_BOOST = register(
            "gliding_boost", EntityDataType.living(GlidingBoost.CODEC)
                    .networkSynchronized(GlidingBoost.STREAM_CODEC)
                    .allowServerboundSynchronize()
                    .defaultValue(GlidingBoost.ZERO)
                    .serverTicker(NarakaEntityDataTypes::serverTickGlidingBoost)
                    .clientTicker(NarakaEntityDataTypes::clientTickGlidingBoost)
                    .noSave()
    );

    public static final HolderProxy<EntityDataType<?, ?>, EntityDataType<List<DynamicPostEffect>, Player>> DYNAMIC_POST_EFFECTS = register(
            "dynamic_post_effects", EntityDataType.player(DynamicPostEffect.CODEC.listOf())
                    .networkSynchronized(DynamicPostEffect.STREAM_CODEC.apply(ByteBufCodecs.list()))
                    .defaultValue(List.of())
                    .serverTicker(DynamicPostEffectHelper::serverTick)
                    .noSave()
    );

    private static void tickPurifiedSoulFire(ServerLevel level, LivingEntity livingEntity, int purifiedSoulFireTick) {
        if (purifiedSoulFireTick > 0) {
            if (purifiedSoulFireTick % 20 == 0)
                livingEntity.hurtServer(level, NarakaDamageSources.purifiedSoulFire(livingEntity.registryAccess()), 6);
            EntityDataHelper.setEntityData(livingEntity, PURIFIED_SOUL_FIRE_TICK.get(), purifiedSoulFireTick - 1);
        } else {
            EntityDataHelper.removeEntityData(livingEntity, PURIFIED_SOUL_FIRE_TICK.get());
        }
    }

    private static void tickScarfWavingData(Level level, LivingEntity livingEntity, ScarfWavingData scarfWavingData) {
        scarfWavingData.update(
                livingEntity.getDeltaMovement(),
                livingEntity.yBodyRot,
                livingEntity.onGround(),
                livingEntity.getPose() == Pose.FALL_FLYING || livingEntity.getPose() == Pose.SWIMMING
        );
    }

    private static void tickBeamEffects(Level level, Entity entity, List<BeamEffect> beamEffects) {
        List<BeamEffect> finished = beamEffects.stream()
                .filter(beamEffect -> beamEffect.isFinished(entity.tickCount))
                .toList();
        BeamEffectsHelper.remove(entity, finished);
    }

    private static void clientTickGlidingBoost(Level level, LivingEntity livingEntity, GlidingBoost glidingBoost) {
        GlidingBoost updated = glidingBoost.update(livingEntity);

        if (updated.value() <= 0 && updated.decreased()) {
            EntityDataHelper.removeEntityData(livingEntity, GLIDING_BOOST.get());
        } else {
            EntityDataHelper.setEntityData(livingEntity, GLIDING_BOOST.get(), updated);
        }
    }

    private static void serverTickGlidingBoost(Level level, LivingEntity livingEntity, GlidingBoost glidingBoost) {
        if (livingEntity instanceof ServerPlayer player) {
            if (glidingBoost.value() > 0) {
                float exhaustion = NarakaConfig.COMMON.glidingBoostExhaustion.getValue();
                if (player.isSprinting())
                    exhaustion *= 1.5f;
                player.causeFoodExhaustion(exhaustion);
                DynamicPostEffectHelper.add(player, NarakaDynamicPostEffects.RADIAL_BLUR, 20);
            } else {
                DynamicPostEffectHelper.remove(player, NarakaDynamicPostEffects.RADIAL_BLUR);
            }
        }
    }

    private static <T, E extends Entity> HolderProxy<EntityDataType<?, ?>, EntityDataType<T, E>> register(String name, EntityDataType.Builder<T, E> builder) {
        return RegistryProxy.register(NarakaRegistries.Keys.ENTITY_DATA_TYPE, name, () -> builder.id(NarakaMod.identifier(name)).build());
    }

    public static void initialize(NarakaInitializer initializer) {
        initializer.runAfterRegistryLoaded(StigmaHelper::initialize);
    }
}
