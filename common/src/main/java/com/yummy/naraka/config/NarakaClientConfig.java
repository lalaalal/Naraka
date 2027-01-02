package com.yummy.naraka.config;

public class NarakaClientConfig extends StaticConfiguration {
    public final ConfigValue<Boolean> playHerobrineBossMusic = define("play_herobrine_boss_music", true);

    public final ConfigValue<Float> chromaticAberrationMultiplier = define("chromatic_aberration_intensity", 1f);
    public final ConfigValue<Float> bloomMultiplier = define("bloom_intensity", 3f);
    public final ConfigValue<Float> radialBlurMultiplier = define("radial_blur_intensity", 1f);
    public final ConfigValue<Float> glitchMultiplier = define("glitch_intensity", 1f);

    public final ConfigValue<Boolean> displayGlidingBoostTip = define("display_gliding_boost_tip", true);
    public final ConfigValue<Boolean> enableOreSeeThrough = define("enable_ore_see_through", true);
    public final ConfigValue<Integer> oreSeeThroughRange = define("ore_see_through_range", 20);
    public final ConfigValue<Integer> herobrineSkyCloudSpeed = define("herobrine_sky_cloud_speed", 700);

    public final ConfigValue<Boolean> useVanillaCape = define("use_vanilla_cape", false)
            .comment("Uses vanilla cape instead of herobrine cape");

    public final ConfigValue<Float> cameraShakingSpeed = define("camera_shaking_speed", 4f);
    public final ConfigValue<Float> cameraShakingStrength = define("camera_shaking_strength", 0.025f);

    public final ConfigValue<Boolean> disableWorldOpenExperimentalWarning = define("disable_world_open_experimental_warning", false);

    public NarakaClientConfig() {
        super("naraka-client", PropertiesConfigFile::new);
    }
}
