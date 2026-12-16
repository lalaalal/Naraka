package com.yummy.naraka.core.posteffects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yummy.naraka.network.NarakaStreamCodecs;
import com.yummy.naraka.util.NarakaExtraCodecs;
import com.yummy.naraka.util.interpolation.CompositeEasing;
import com.yummy.naraka.util.interpolation.NarakaEasingFunctions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.joml.Vector2f;
import org.joml.Vector2fc;

public record GlitchConfig(int duration, float maxGlitchChance, Vector2fc minGridSize,
                           Vector2fc maxGridSize, CompositeEasing easing) implements PostEffectConfig {
    public static final MapCodec<GlitchConfig> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.INT.fieldOf("duration").forGetter(GlitchConfig::duration),
                    Codec.FLOAT.fieldOf("max_glitch_chance").forGetter(GlitchConfig::maxGlitchChance),
                    NarakaExtraCodecs.VECTOR2F.fieldOf("min_grid_size").forGetter(GlitchConfig::minGridSize),
                    NarakaExtraCodecs.VECTOR2F.fieldOf("max_grid_size").forGetter(GlitchConfig::maxGridSize),
                    CompositeEasing.CODEC.fieldOf("easing").forGetter(GlitchConfig::easing)
            ).apply(instance, GlitchConfig::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, GlitchConfig> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            GlitchConfig::duration,
            ByteBufCodecs.FLOAT,
            GlitchConfig::maxGlitchChance,
            NarakaStreamCodecs.VECTOR2F,
            GlitchConfig::minGridSize,
            NarakaStreamCodecs.VECTOR2F,
            GlitchConfig::maxGridSize,
            CompositeEasing.STREAM_CODEC,
            GlitchConfig::easing,
            GlitchConfig::new
    );

    public static final Vector2fc DEFAULT_MIN_GRID = new Vector2f(2.0f, 12.0f);
    public static final Vector2fc DEFAULT_MAX_GRID = new Vector2f(10.0f, 40.0f);

    public static final Vector2fc ENTER_PHASE3_MIN_GRID = new Vector2f(2.0f, 12.0f);
    public static final Vector2fc ENTER_PHASE3_MAX_GRID = new Vector2f(6.0f, 20.0f);

    public static final CompositeEasing DEFAULT_EASING = CompositeEasing.roundTrip(NarakaEasingFunctions.EASE_OUT, NarakaEasingFunctions.EASE_OUT);

    public static final GlitchConfig DEFAULT = new GlitchConfig(40, 0.25f, DEFAULT_MIN_GRID, DEFAULT_MAX_GRID, DEFAULT_EASING);
    public static final GlitchConfig ENTER_PHASE3 = new GlitchConfig(40, 0.15f, ENTER_PHASE3_MIN_GRID, ENTER_PHASE3_MAX_GRID, DEFAULT_EASING);

    @Override
    public DynamicPostEffectType<?> type() {
        return NarakaDynamicPostEffectTypes.GLITCH.get();
    }
}
