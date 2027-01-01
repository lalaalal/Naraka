package com.yummy.naraka.core.posteffects;

import com.mojang.serialization.MapCodec;
import com.yummy.naraka.core.registries.HolderProxy;
import com.yummy.naraka.core.registries.NarakaRegistries;
import com.yummy.naraka.core.registries.RegistryProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

public class NarakaDynamicPostEffectTypes {
    public static final HolderProxy<DynamicPostEffectType<?>, DynamicPostEffectType<ChromaticAberrationConfig>> CHROMATIC_ABERRATION = register(
            NarakaDynamicPostEffects.CHROMATIC_ABERRATION,
            ChromaticAberrationConfig.MAP_CODEC,
            ChromaticAberrationConfig.STREAM_CODEC,
            ChromaticAberrationConfig.class,
            () -> ChromaticAberrationConfig.DEFAULT
    );

    public static final HolderProxy<DynamicPostEffectType<?>, DynamicPostEffectType<RyoikiTenkaiConfig>> RYOIKI_GREEN = register(
            NarakaDynamicPostEffects.RYOIKI_GREEN,
            RyoikiTenkaiConfig.GREEN_MAP_CODEC,
            RyoikiTenkaiConfig.GREEN_STREAM_CODEC,
            RyoikiTenkaiConfig.class,
            () -> RyoikiTenkaiConfig.green(50, 10)
    );

    public static final HolderProxy<DynamicPostEffectType<?>, DynamicPostEffectType<RyoikiTenkaiConfig>> RYOIKI_GRAY = register(
            NarakaDynamicPostEffects.RYOIKI_GRAY,
            RyoikiTenkaiConfig.GRAY_MAP_CODEC,
            RyoikiTenkaiConfig.GRAY_STREAM_CODEC,
            RyoikiTenkaiConfig.class,
            () -> RyoikiTenkaiConfig.gray(50, 10)
    );

    public static final HolderProxy<DynamicPostEffectType<?>, DynamicPostEffectType<GlitchConfig>> GLITCH = register(
            NarakaDynamicPostEffects.GLITCH,
            GlitchConfig.MAP_CODEC,
            GlitchConfig.STREAM_CODEC,
            GlitchConfig.class,
            () -> GlitchConfig.DEFAULT
    );

    public static final HolderProxy<DynamicPostEffectType<?>, DynamicPostEffectType<RadialBlurConfig>> RADIAL_BLUR = register(
            NarakaDynamicPostEffects.RADIAL_BLUR,
            RadialBlurConfig.MAP_CODEC,
            RadialBlurConfig.STREAM_CODEC,
            RadialBlurConfig.class,
            () -> RadialBlurConfig.START_FROM_ZERO
    );

    private static <T extends DynamicPostEffectConfig> HolderProxy<DynamicPostEffectType<?>, DynamicPostEffectType<T>> register(Identifier id, MapCodec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, Class<T> type, Supplier<T> defaultConfig) {
        return RegistryProxy.register(NarakaRegistries.Keys.DYNAMIC_POST_EFFECT_TYPE, id, () -> new DynamicPostEffectType<>(id, codec, streamCodec, type, defaultConfig));
    }

    public static void initialize() {

    }
}
