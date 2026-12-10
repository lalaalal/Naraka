package com.yummy.naraka.client.particle;

import com.yummy.naraka.client.core.ClientRegistryProxy;
import com.yummy.naraka.core.particles.NarakaParticleTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class NarakaParticleProviders {
    public static void initialize() {
        register(NarakaParticleTypes.DRIPPING_NECTARIUM, NectariumParticle::createNectariumHangParticle);
        register(NarakaParticleTypes.FALLING_NECTARIUM, NectariumParticle::createNectariumFallParticle);
        register(NarakaParticleTypes.LANDING_NECTARIUM, NectariumParticle::createNectariumLandParticle);
        register(NarakaParticleTypes.SOUL, SoulParticle.Provider::new);
        register(NarakaParticleTypes.HEROBRINE_SPAWN, TurningParticle::herobrineSpawn);
        register(NarakaParticleTypes.PARRYING, TurningParticle::parrying);
        register(NarakaParticleTypes.NARAKA_FLAME, NarakaFlame.Provider::new);
        register(NarakaParticleTypes.FLICKER, BlinkParticle.Provider::new);
        register(NarakaParticleTypes.STARDUST, BlinkParticle.Provider::withGlowing);
        register(NarakaParticleTypes.TELEPORT, BlinkParticle.Provider::withGlowing);
        register(NarakaParticleTypes.LOCKED_HEALTH, LockedHealthParticle.Provider::new);
    }

    private static <T extends ParticleOptions> void register(Holder<ParticleType<?>> particle, ParticleResources.SpriteParticleRegistration<T> provider) {
        ParticleResources.MutableSpriteSet spriteSet = new ParticleResources.MutableSpriteSet();
        ResourceKey<ParticleProvider<?>> key = particleTypeKey(particle);
        Identifier id = key.identifier();
        ParticleResources.SPRITE_SETS.put(key, spriteSet);
        ClientRegistryProxy.register(ClientRegistries.PARTICLE_PROVIDER, id, () -> provider.create(spriteSet));
    }

    private static Identifier id(Holder<? extends ParticleType<?>> particle) {
        return particle.unwrapKey()
                .orElseThrow()
                .identifier();
    }

    private static ResourceKey<ParticleProvider<?>> particleTypeKey(Holder<? extends ParticleType<?>> particle) {
        return ResourceKey.create(ClientRegistries.PARTICLE_PROVIDER, id(particle));
    }
}
