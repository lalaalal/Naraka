package com.yummy.naraka.client.renderer.entity;

import com.yummy.naraka.client.core.ClientRegistryProxy;
import com.yummy.naraka.core.registries.HolderProxy;
import com.yummy.naraka.world.entity.NarakaEntityTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class NarakaEntityRendererProviders {
    @SuppressWarnings("NullableProblems")
    public static void initialize() {
        register(NarakaEntityTypes.HEROBRINE, HerobrineRenderer::new);
        register(NarakaEntityTypes.ORIGIN_HEROBRINE, OriginHerobrineRenderer::new);
        register(NarakaEntityTypes.SHADOW_HEROBRINE, ShadowHerobrineRenderer::new);
        register(NarakaEntityTypes.DIAMOND_GOLEM, DiamondGolemRenderer::new);

        register(NarakaEntityTypes.MAGIC_CIRCLE, MagicCircleRenderer::new);

        register(NarakaEntityTypes.THROWN_MIGHTY_HOLY_SPEAR, SpearRenderer::new);
        register(NarakaEntityTypes.THROWN_SPEAR, SpearRenderer::new);
        register(NarakaEntityTypes.THROWN_SPEAR_OF_LONGINUS, SpearRenderer::longinus);

        register(NarakaEntityTypes.CORRUPTED_STAR, CorruptedStarRenderer::new);
        register(NarakaEntityTypes.NARAKA_FIREBALL, NarakaFireballRenderer::new);
        register(NarakaEntityTypes.PICKAXE_SLASH, PickaxeSlashRenderer::new);
        register(NarakaEntityTypes.COLORED_LIGHTNING_BOLT, ColoredLightningBoltRenderer::new);
        register(NarakaEntityTypes.MASSIVE_LIGHTNING, MassiveLightningRenderer::new);
        register(NarakaEntityTypes.LIGHTNING_CIRCLE, LightningCircleRenderer::new);
        register(NarakaEntityTypes.NARAKA_PICKAXE, NarakaPickaxeRenderer::new);
        register(NarakaEntityTypes.NARAKA_SWORD, NarakaSwordRenderer::new);

        register(NarakaEntityTypes.SHINY_EFFECT, ShinyEffectRenderer::new);
        register(NarakaEntityTypes.AREA_EFFECT, AreaEffectRenderer::new);
        register(NarakaEntityTypes.NARAKA_PORTAL, NarakaPortalRenderer::new);

        register(NarakaEntityTypes.LONGINUS_PILLAR, LonginusPillarRenderer::new);
        register(NarakaEntityTypes.FLASH_EXPLOSION, FlashExplosionRenderer::new);
    }

    private static <T extends Entity, D extends T> void register(HolderProxy<EntityType<?>, EntityType<D>> type, EntityRendererProvider<T> provider) {
        ClientRegistryProxy.register(ClientRegistries.ENTITY_RENDERER, type.key().identifier(), () -> provider);
    }
}
