package com.yummy.naraka.network.packet;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.network.NarakaStreamCodecs;
import com.yummy.naraka.util.interpolation.EasingFunction;
import com.yummy.naraka.util.interpolation.Interpolation;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.sounds.SoundSource;

public record SoundControlPacket(SoundSource source, float targetVolume, int duration,
                                 Holder<EasingFunction> easing) implements CustomPacketPayload {
    public static final Type<SoundControlPacket> TYPE = new Type<>(NarakaMod.location("sound_control"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SoundControlPacket> CODEC = StreamCodec.composite(
            NarakaStreamCodecs.SOUND_SOURCE,
            SoundControlPacket::source,
            ByteBufCodecs.FLOAT,
            SoundControlPacket::targetVolume,
            ByteBufCodecs.INT,
            SoundControlPacket::duration,
            EasingFunction.STREAM_CODEC,
            SoundControlPacket::easing,
            SoundControlPacket::new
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
