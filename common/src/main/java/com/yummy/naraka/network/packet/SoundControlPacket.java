package com.yummy.naraka.network.packet;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.network.CustomPacketPayload;
import com.yummy.naraka.util.NarakaExtraCodecs;
import com.yummy.naraka.util.interpolation.EasingFunction;
import com.yummy.naraka.util.interpolation.Interpolation;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundSource;

public record SoundControlPacket(SoundSource source, float targetVolume, int duration,
                                 Holder<EasingFunction> easing) implements CustomPacketPayload<SoundControlPacket> {

    public static final Codec<SoundControlPacket> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    NarakaExtraCodecs.SOUND_SOURCE.fieldOf("source").forGetter(SoundControlPacket::source),
                    Codec.FLOAT.fieldOf("target_volume").forGetter(SoundControlPacket::targetVolume),
                    Codec.INT.fieldOf("duration").forGetter(SoundControlPacket::duration),
                    EasingFunction.CODEC.fieldOf("easing").forGetter(SoundControlPacket::easing)
            ).apply(instance, SoundControlPacket::new)
    );

    public static final Type<SoundControlPacket> TYPE = new CodecType<>(NarakaMod.location("sound_control"),
            SoundControlPacket.class,
            CODEC
    );

    public static SoundControlPacket increase(SoundSource source, int duration, Holder<EasingFunction> easing) {
        return new SoundControlPacket(source, 1, duration, easing);
    }

    public static SoundControlPacket decrease(SoundSource source, int duration, Holder<EasingFunction> easing) {
        return new SoundControlPacket(source, 0, duration, easing);
    }

    @Override
    public Type<SoundControlPacket> type() {
        return TYPE;
    }

    public float interpolate(float t, float startVolume) {
        return Interpolation.interpolate(t, startVolume, targetVolume, easing.value());
    }
}
