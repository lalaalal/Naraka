package com.yummy.naraka.client;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.client.animation.AnimationMapper;
import com.yummy.naraka.client.color.NarakaItemTintSources;
import com.yummy.naraka.client.event.NarakaClientEvents;
import com.yummy.naraka.client.gui.components.HealthSlotOverlayExtension;
import com.yummy.naraka.client.gui.hud.DeathCountHud;
import com.yummy.naraka.client.gui.hud.LockedHealthHud;
import com.yummy.naraka.client.gui.hud.StigmaHud;
import com.yummy.naraka.client.gui.hud.WhiteHud;
import com.yummy.naraka.client.init.*;
import com.yummy.naraka.client.particle.*;
import com.yummy.naraka.client.renderer.ItemRenderRegistry;
import com.yummy.naraka.client.renderer.NarakaRenderPhases;
import com.yummy.naraka.client.renderer.NarakaRenderTargets;
import com.yummy.naraka.client.renderer.NarakaSkyRenderer;
import com.yummy.naraka.client.renderer.blockentity.NarakaPortalBlockEntityRenderer;
import com.yummy.naraka.client.renderer.blockentity.SoulSmithingBlockEntityRenderer;
import com.yummy.naraka.client.renderer.blockentity.SoulStabilizerBlockEntityRenderer;
import com.yummy.naraka.client.renderer.entity.*;
import com.yummy.naraka.client.renderer.special.SoulSmithingBlockSpecialRenderer;
import com.yummy.naraka.client.renderer.special.SoulStabilizerSpecialRenderer;
import com.yummy.naraka.client.renderer.special.SpearOfLonginusSpecialRenderer;
import com.yummy.naraka.client.renderer.special.SpearSpecialRenderer;
import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.core.particles.NarakaParticleTypes;
import com.yummy.naraka.data.lang.LanguageKey;
import com.yummy.naraka.network.NarakaNetworks;
import com.yummy.naraka.world.NarakaDimensions;
import com.yummy.naraka.world.block.NarakaBlocks;
import com.yummy.naraka.world.block.entity.NarakaBlockEntityTypes;
import com.yummy.naraka.world.entity.NarakaEntityTypes;
import com.yummy.naraka.world.item.NarakaItems;
import com.yummy.naraka.world.overlay.NarakaProgressOverlayExtensionTypes;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;

public final class NarakaModClient {
    public static void initialize(NarakaClientInitializer initializer) {
        NarakaClientServices.initialize();
        NarakaClientServices.CLIENT_EVENT_INITIALIZER.initialize();

        NarakaItemTintSources.initialize();
        NarakaModelLayers.initialize();
        NarakaRenderPipelines.initialize();
        NarakaRenderTypes.initialize();
        NarakaNetworks.initializeClient();

        registerParticles();
        registerSpecialRenderers();

        registerEntityRenderers();
        registerBlockEntityRenderers();
        registerHudRenders();
        registerMenus();
        registerKeyMappings();
        DimensionSkyRendererRegistry.register(NarakaDimensions.NARAKA, NarakaSkyRenderer::new);
        BuiltinResourcePackRegistry.register(NarakaMod.identifier("naraka_alternative"), Component.literal("Naraka Alternative"));

        LevelRenderTargetBundleRegistry.register(NarakaRenderTargets.RYOIKI_MASK, narakaRenderTargets -> narakaRenderTargets.ryoikiMask);
        LevelRenderTargetBundleRegistry.register(NarakaRenderTargets.BLOOM_MASK, narakaRenderTargets -> narakaRenderTargets.kawase[0]);

        FeatureRenderPhaseRegistry.register(NarakaRenderPhases.RYOIKI_MASK, renderType -> renderType == NarakaRenderTypes.ryoikiMask());
        FeatureRenderPhaseRegistry.register(NarakaRenderPhases.BLOOM_MASK, renderType -> renderType == NarakaRenderTypes.bloomMask());

        AnimationMapper.initialize();

        initializer.runAfterRegistryLoaded(NarakaModClient::onRegistryLoaded);
        initializer.runAfterRegistryLoaded(NarakaConfig::checkIris);
    }

    private static void registerSpecialRenderers() {
        SpecialModelRendererRegistry.registerCodecId(NarakaMod.identifier("soul_stabilizer"), SoulStabilizerSpecialRenderer.Unbaked.CODEC);
        SpecialModelRendererRegistry.registerCodecId(NarakaMod.identifier("soul_smithing_block"), SoulSmithingBlockSpecialRenderer.Unbaked.CODEC);
        SpecialModelRendererRegistry.registerCodecId(NarakaMod.identifier("spear"), SpearSpecialRenderer.Unbaked.CODEC);
        SpecialModelRendererRegistry.registerCodecId(NarakaMod.identifier("spear_of_longinus"), SpearOfLonginusSpecialRenderer.Unbaked.CODEC);

        SpecialModelRendererRegistry.registerBlock(NarakaBlocks.SOUL_STABILIZER, new SoulStabilizerSpecialRenderer.Unbaked());
        SpecialModelRendererRegistry.registerBlock(NarakaBlocks.SOUL_SMITHING_BLOCK, new SoulSmithingBlockSpecialRenderer.Unbaked());
    }

    private static void onRegistryLoaded() {
        initializeItems();
        initializeBlocks();
        ProgressOverlayExtensionFactoryRegistry.register(NarakaProgressOverlayExtensionTypes.ORIGIN_HEROBRINE, () -> new HealthSlotOverlayExtension(7));

        NarakaClientEvents.initialize();

        NarakaMod.isModLoaded = true;
    }

    private static void initializeItems() {
        ItemRenderRegistry.registerRenderType(NarakaItems.HEROBRINE_SCARF, NarakaRenderTypes.longinusCutout(NarakaTextures.LOCATION_ITEMS), _ -> !NarakaClientContext.SHADER_ENABLED.getValue());
        ItemRenderRegistry.registerRenderType(NarakaItems.NARAKA_PICKAXE, RenderTypes.itemTranslucent(NarakaTextures.LOCATION_ITEMS));
    }

    private static void initializeBlocks() {

    }

    private static void registerBlockEntityRenderers() {
        BlockEntityRendererRegistry.register(NarakaBlockEntityTypes.SOUL_STABILIZER, SoulStabilizerBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(NarakaBlockEntityTypes.SOUL_SMITHING, SoulSmithingBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(NarakaBlockEntityTypes.NARAKA_PORTAL, NarakaPortalBlockEntityRenderer::new);
    }

    private static void registerEntityRenderers() {
        EntityRendererRegistry.register(NarakaEntityTypes.HEROBRINE, HerobrineRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.ORIGIN_HEROBRINE, OriginHerobrineRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.SHADOW_HEROBRINE, ShadowHerobrineRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.DIAMOND_GOLEM, DiamondGolemRenderer::new);

        EntityRendererRegistry.register(NarakaEntityTypes.MAGIC_CIRCLE, MagicCircleRenderer::new);

        EntityRendererRegistry.register(NarakaEntityTypes.THROWN_MIGHTY_HOLY_SPEAR, SpearRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.THROWN_SPEAR, SpearRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.THROWN_SPEAR_OF_LONGINUS, SpearRenderer::longinus);

        EntityRendererRegistry.register(NarakaEntityTypes.CORRUPTED_STAR, CorruptedStarRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.NARAKA_FIREBALL, NarakaFireballRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.PICKAXE_SLASH, PickaxeSlashRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.COLORED_LIGHTNING_BOLT, ColoredLightningBoltRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.MASSIVE_LIGHTNING, MassiveLightningRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.LIGHTNING_CIRCLE, LightningCircleRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.NARAKA_PICKAXE, NarakaPickaxeRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.NARAKA_SWORD, NarakaSwordRenderer::new);

        EntityRendererRegistry.register(NarakaEntityTypes.SHINY_EFFECT, ShinyEffectRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.AREA_EFFECT, AreaEffectRenderer::new);
        EntityRendererRegistry.register(NarakaEntityTypes.NARAKA_PORTAL, NarakaPortalRenderer::new);
    }

    private static void registerHudRenders() {
        HudRendererRegistry.registerPostLayer(NarakaMod.identifier("hud", "death_count"), DeathCountHud::new);
        HudRendererRegistry.registerPostLayer(NarakaMod.identifier("hud", "stigma"), StigmaHud::new);
        HudRendererRegistry.registerPostLayer(NarakaMod.identifier("hud", "locked_health"), LockedHealthHud::new);
        HudRendererRegistry.registerPreLayer(NarakaMod.identifier("hud", "white"), WhiteHud::new);
    }

    private static void registerMenus() {

    }

    private static void registerParticles() {
        ParticleProviderRegistry.register(NarakaParticleTypes.DRIPPING_NECTARIUM, NectariumParticle::createNectariumHangParticle);
        ParticleProviderRegistry.register(NarakaParticleTypes.FALLING_NECTARIUM, NectariumParticle::createNectariumFallParticle);
        ParticleProviderRegistry.register(NarakaParticleTypes.LANDING_NECTARIUM, NectariumParticle::createNectariumLandParticle);
        ParticleProviderRegistry.register(NarakaParticleTypes.SOUL, SoulParticle.Provider::new);
        ParticleProviderRegistry.register(NarakaParticleTypes.HEROBRINE_SPAWN, TurningParticle::herobrineSpawn);
        ParticleProviderRegistry.register(NarakaParticleTypes.PARRYING, TurningParticle::parrying);
        ParticleProviderRegistry.register(NarakaParticleTypes.NARAKA_FLAME, NarakaFlame.Provider::new);
        ParticleProviderRegistry.register(NarakaParticleTypes.FLICKER, BlinkParticle.Provider::new);
        ParticleProviderRegistry.register(NarakaParticleTypes.STARDUST, BlinkParticle.Provider::withGlowing);
        ParticleProviderRegistry.register(NarakaParticleTypes.TELEPORT, BlinkParticle.Provider::withGlowing);
        ParticleProviderRegistry.register(NarakaParticleTypes.LOCKED_HEALTH, LockedHealthParticle.Provider::new);
    }

    private static void registerKeyMappings() {
        KeyMappingRegistry.register(NarakaKeyMappings.TOGGLE_ORE_SEE_THROUGH, (minecraft, keyMapping) -> {
            if (keyMapping.consumeClick()) {
                boolean enabled = !NarakaConfig.CLIENT.enableOreSeeThrough.getValue();
                NarakaConfig.CLIENT.enableOreSeeThrough.set(enabled);
                NarakaConfig.CLIENT.saveValues();
                if (minecraft.player != null)
                    minecraft.player.sendOverlayMessage(Component.translatable(LanguageKey.toggleOreSeeThroughMessage(enabled)));
            }
        });
    }
}
