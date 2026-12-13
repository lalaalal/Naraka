package com.yummy.naraka.util;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

/**
 * Float specific interpolation to avoid auto boxing and to use codec.
 * {@link Interpolation#interpolate(float, float, float, EasingFunction)} to use other {@linkplain EasingFunction}
 */
public enum FloatInterpolation implements Interpolation.Float, StringRepresentable {
    LINEAR(EasingFunction.IDENTITY),
    EASE_OUT(EasingFunction.EASE_OUT),
    EASE_IN(EasingFunction.EASE_IN),
    ;

    public static final Codec<FloatInterpolation> CODEC = StringRepresentable.fromEnum(FloatInterpolation::values);
    public static final StreamCodec<ByteBuf, FloatInterpolation> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC, NbtAccounter::defaultQuota);

    private final EasingFunction easingFunction;

    FloatInterpolation(EasingFunction easingFunction) {
        this.easingFunction = easingFunction;
    }

    @Override
    public float apply(float t, float from, float to) {
        return Mth.lerp(easingFunction.apply(t), from, to);
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase();
    }
}
