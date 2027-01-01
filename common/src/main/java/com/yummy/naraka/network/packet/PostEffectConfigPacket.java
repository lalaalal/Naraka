package com.yummy.naraka.network.packet;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.core.posteffects.DynamicPostEffectConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record PostEffectConfigPacket(DynamicPostEffectConfig config) implements CustomPacketPayload {
    public static final Type<PostEffectConfigPacket> TYPE = new Type<>(NarakaMod.identifier("post_effect_config"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PostEffectConfigPacket> CODEC = DynamicPostEffectConfig.STREAM_CODEC.map(PostEffectConfigPacket::new, PostEffectConfigPacket::config);

    @Override
    public Type<PostEffectConfigPacket> type() {
        return TYPE;
    }
}
