package com.yummy.naraka.core.posteffects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yummy.naraka.util.interpolation.CompositeEasing;
import com.yummy.naraka.util.interpolation.NarakaEasingFunctions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

public record RadialBlurConfig(Optional<Float> startIntensity, Optional<Float> startZoom, float endIntensity,
                               float endZoom, float duration, CompositeEasing easing,
                               int blurSamples) implements DynamicPostEffectConfig {
    public static final MapCodec<RadialBlurConfig> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.FLOAT.optionalFieldOf("start_intensity").forGetter(RadialBlurConfig::startIntensity),
                    Codec.FLOAT.optionalFieldOf("start_zoom").forGetter(config -> config.startZoom),
                    Codec.FLOAT.fieldOf("end_intensity").forGetter(RadialBlurConfig::endIntensity),
                    Codec.FLOAT.fieldOf("end_zoom").forGetter(RadialBlurConfig::endIntensity),
                    Codec.FLOAT.fieldOf("duration").forGetter(RadialBlurConfig::duration),
                    CompositeEasing.CODEC.fieldOf("easing").forGetter(RadialBlurConfig::easing),
                    Codec.INT.fieldOf("blur_samples").forGetter(RadialBlurConfig::blurSamples)
            ).apply(instance, RadialBlurConfig::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, RadialBlurConfig> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
            RadialBlurConfig::startIntensity,
            ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
            RadialBlurConfig::startZoom,
            ByteBufCodecs.FLOAT,
            RadialBlurConfig::endIntensity,
            ByteBufCodecs.FLOAT,
            RadialBlurConfig::endZoom,
            ByteBufCodecs.FLOAT,
            RadialBlurConfig::duration,
            CompositeEasing.STREAM_CODEC,
            RadialBlurConfig::easing,
            ByteBufCodecs.INT,
            RadialBlurConfig::blurSamples,
            RadialBlurConfig::new
    );

    public static final int DEFAULT_DURATION = 20;

    public static final CompositeEasing EASE_OUT = CompositeEasing.single(NarakaEasingFunctions.EASE_OUT, false);
    public static final CompositeEasing LINEAR = CompositeEasing.single(NarakaEasingFunctions.LINEAR, false);

    public static final RadialBlurConfig ZERO = new RadialBlurConfig(Optional.of(0f), Optional.of(0f), 0, 0, 0, LINEAR, 0);
    public static final RadialBlurConfig START_FROM_ZERO = new RadialBlurConfig(Optional.of(0f), Optional.of(0f), 1, 0.15f, 20, EASE_OUT, 12);
    public static final RadialBlurConfig START_NORMAL = start(DEFAULT_DURATION);
    public static final RadialBlurConfig START_SPRINT = new RadialBlurConfig(Optional.empty(), Optional.empty(), 1.25f, 0.3f, 20, EASE_OUT, 12);

    public static RadialBlurConfig start(float duration) {
        return new RadialBlurConfig(Optional.empty(), Optional.empty(), 1, 0.15f, duration, EASE_OUT, 12);
    }

    public static RadialBlurConfig stop(float duration) {
        return new RadialBlurConfig(Optional.empty(), Optional.empty(), 0, 0, duration, LINEAR, 12);
    }

    @Override
    public DynamicPostEffectType<?> type() {
        return NarakaDynamicPostEffectTypes.RADIAL_BLUR.get();
    }
}
