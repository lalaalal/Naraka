package com.yummy.naraka.core.posteffects;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public interface DynamicPostEffectConfig {
    Codec<DynamicPostEffectConfig> CODEC = DynamicPostEffectType.CODEC.dispatch(DynamicPostEffectConfig::type, DynamicPostEffectType::codec);
    StreamCodec<RegistryFriendlyByteBuf, DynamicPostEffectConfig> STREAM_CODEC = DynamicPostEffectType.STREAM_CODEC.dispatch(DynamicPostEffectConfig::type, DynamicPostEffectType::streamCodec);

    DynamicPostEffectType<?> type();

    float duration();

    default Identifier id() {
        return type().id();
    }
}
