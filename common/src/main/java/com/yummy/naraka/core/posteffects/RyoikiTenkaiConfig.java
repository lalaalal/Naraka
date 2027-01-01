package com.yummy.naraka.core.posteffects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.BiFunction;

public record RyoikiTenkaiConfig(DynamicPostEffectType<?> type, float restoreStartTime,
                                 float restoreDuration) implements DynamicPostEffectConfig {
    public static final MapCodec<RyoikiTenkaiConfig> GRAY_MAP_CODEC = createMapCodec(RyoikiTenkaiConfig::gray);
    public static final MapCodec<RyoikiTenkaiConfig> GREEN_MAP_CODEC = createMapCodec(RyoikiTenkaiConfig::green);

    public static final StreamCodec<ByteBuf, RyoikiTenkaiConfig> GRAY_STREAM_CODEC = createStreamCodec(RyoikiTenkaiConfig::gray);
    public static final StreamCodec<ByteBuf, RyoikiTenkaiConfig> GREEN_STREAM_CODEC = createStreamCodec(RyoikiTenkaiConfig::green);

    private static MapCodec<RyoikiTenkaiConfig> createMapCodec(BiFunction<Float, Float, RyoikiTenkaiConfig> constructor) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                        Codec.FLOAT.fieldOf("restore_start_time").forGetter(RyoikiTenkaiConfig::restoreStartTime),
                        Codec.FLOAT.fieldOf("restore_duration").forGetter(RyoikiTenkaiConfig::restoreDuration)
                ).apply(instance, constructor)
        );
    }

    private static StreamCodec<ByteBuf, RyoikiTenkaiConfig> createStreamCodec(BiFunction<Float, Float, RyoikiTenkaiConfig> constructor) {
        return StreamCodec.composite(
                ByteBufCodecs.FLOAT,
                RyoikiTenkaiConfig::restoreStartTime,
                ByteBufCodecs.FLOAT,
                RyoikiTenkaiConfig::restoreDuration,
                constructor
        );
    }

    public static RyoikiTenkaiConfig green(float restoreStartTime, float restoreDuration) {
        return new RyoikiTenkaiConfig(NarakaDynamicPostEffectTypes.RYOIKI_GREEN.get(), restoreStartTime, restoreDuration);
    }

    public static RyoikiTenkaiConfig gray(float restoreStartTime, float restoreDuration) {
        return new RyoikiTenkaiConfig(NarakaDynamicPostEffectTypes.RYOIKI_GRAY.get(), restoreStartTime, restoreDuration);
    }

    @Override
    public float duration() {
        return restoreStartTime + restoreDuration;
    }
}
