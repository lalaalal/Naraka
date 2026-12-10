package com.yummy.naraka.client;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.client.animation.AnimationMapper;
import com.yummy.naraka.client.color.NarakaItemTintSources;
import com.yummy.naraka.client.core.ClientRegistryProxy;
import com.yummy.naraka.client.event.NarakaClientEvents;
import com.yummy.naraka.client.gui.components.HealthSlotOverlayExtension;
import com.yummy.naraka.client.gui.hud.DeathCountHud;
import com.yummy.naraka.client.gui.hud.LockedHealthHud;
import com.yummy.naraka.client.gui.hud.StigmaHud;
import com.yummy.naraka.client.gui.hud.WhiteHud;
import com.yummy.naraka.client.init.*;
import com.yummy.naraka.client.particle.NarakaParticleProviders;
import com.yummy.naraka.client.renderer.*;
import com.yummy.naraka.client.renderer.entity.NarakaEntityRendererProviders;
import com.yummy.naraka.client.renderer.special.NarakaSpecialRendererTypes;
import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.core.registries.RegistryProxy;
import com.yummy.naraka.data.lang.LanguageKey;
import com.yummy.naraka.network.NarakaNetworks;
import com.yummy.naraka.world.NarakaDimensions;
import com.yummy.naraka.world.item.NarakaItems;
import com.yummy.naraka.world.overlay.NarakaProgressOverlayExtensionTypes;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;

public final class NarakaModClient {
    public static void initialize(NarakaClientInitializer initializer) {
        NarakaClientServices.initialize();
        NarakaClientServices.CLIENT_EVENT_INITIALIZER.initialize();

        NarakaParticleProviders.initialize();

        NarakaModelLayers.initialize();
        NarakaRenderPipelines.initialize();
        NarakaRenderTypes.initialize();
        NarakaNetworks.initializeClient();

        NarakaSpecialRendererTypes.initialize();

        NarakaItemTintSources.initialize();
        NarakaEntityRendererProviders.initialize();
        NarakaBlockEntityRendererProviders.initialize();
        registerHudRenders();
        registerKeyMappings();
        DimensionSkyRendererRegistry.register(NarakaDimensions.NARAKA, NarakaSkyRenderer::new);
        BuiltinResourcePackRegistry.register(NarakaMod.identifier("naraka_alternative"), Component.literal("Naraka Alternative"));

        LevelRenderTargetBundleRegistry.register(NarakaRenderTargets.RYOIKI_MASK, narakaRenderTargets -> narakaRenderTargets.ryoikiMask);
        LevelRenderTargetBundleRegistry.register(NarakaRenderTargets.BLOOM_MASK, narakaRenderTargets -> narakaRenderTargets.kawase[0]);

        FeatureRenderPhaseRegistry.register(NarakaRenderPhases.RYOIKI_MASK, renderType -> renderType == NarakaRenderTypes.ryoikiMask());
        FeatureRenderPhaseRegistry.register(NarakaRenderPhases.BLOOM_MASK, renderType -> renderType == NarakaRenderTypes.bloomMask());

        AnimationMapper.initialize();

        ClientRegistryProxy.forEach(RegistryProxy::onRegistrationFinished);
        initializer.runAfterRegistryLoaded(NarakaModClient::onRegistryLoaded);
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

    private static void registerHudRenders() {
        HudRendererRegistry.registerPostLayer(NarakaMod.identifier("hud", "death_count"), DeathCountHud::new);
        HudRendererRegistry.registerPostLayer(NarakaMod.identifier("hud", "stigma"), StigmaHud::new);
        HudRendererRegistry.registerPostLayer(NarakaMod.identifier("hud", "locked_health"), LockedHealthHud::new);
        HudRendererRegistry.registerPreLayer(NarakaMod.identifier("hud", "white"), WhiteHud::new);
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
