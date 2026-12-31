package com.yummy.naraka.config;

public class NarakaCommonConfig extends StaticConfiguration {
    public final ConfigValue<Boolean> showTestCreativeModeTab = define("show_test_creative_mode_tab", false)
            .comment("Restart required");
    public final ConfigValue<Integer> stigmaConsumeTick = define("stigma_consume_tick", 1200);
    public final ConfigValue<Float> herobrineHurtLimitReduce = define("herobrine_hurt_limit_reduce", 2.0f);
    public final ConfigValue<Integer> maxShadowHerobrineSpawn = define("max_shadow_herobrine_spawn", 3);
    public final ConfigValue<Float> fasterLiquidSwimmingSpeed = define("faster_liquid_swimming_speed", 2f);
    public final ConfigValue<Integer> destroyingSanctuarySpeed = define("max_destroying_sanctuary_speed", 80)
            .comment("Set this value 0 to disable destroying the Herobrine Sanctuary");
    public final ConfigValue<Float> maxGlidingBoostSpeed = define("max_gliding_boost_speed", 2f);
    public final ConfigValue<Float> glidingBoostExhaustion = define("gliding_boost_exhaustion", 0.2f);

    public final ConfigValue<Boolean> despawnHerobrineWhenTargetIsDead = define("despawn_herobrine_when_target_is_dead", true);
    public final ConfigValue<Integer> narakaFireballDirectionUpdateInterval = define("naraka_fireball_direction_update_interval", 2);
    public final ConfigValue<Float> herobrinePhase3DpsLimit = define("herobrine_phase_3_dps_limit", 15f)
            .comment("Update every 2 sec");

    public final ConfigValue<Float> narakaPickaxeDamage = define("naraka_pickaxe_damage", 66f)
            .comment("Need to restart game");

    public final ConfigValue<Boolean> breakComboWhenSkillDisabled = define("break_combo_when_skill_disabled", false);
    public final ConfigValue<Boolean> alwaysCombo = define("always_combo", false);
    public final ConfigValue<Integer> stigmaStunDuration = define("stigma_stun_duration", 0)
            .comment("Stigma stun duration in ticks");
    public final ConfigValue<Boolean> enableStigma = define("enable_stigma", true);
    public final ConfigValue<Float> lockHealthRatio = define("lock_health_ratio", 0.1f);

    public final ConfigValue<Integer> soulStabilizerCapacity = define("soul_stabilizer_capacity", 10);
    public final ConfigValue<Integer> soulStabilizerConsume = define("soul_stabilizer_consume", 2);
    public final ConfigValue<Float> narakaDimensionInLiquidSpeedMultiplier = define("naraka_dimension_in_liquid_speed_multiplier", 0.5f);

    public NarakaCommonConfig() {
        super("naraka-common", PropertiesConfigFile::new);
    }
}
