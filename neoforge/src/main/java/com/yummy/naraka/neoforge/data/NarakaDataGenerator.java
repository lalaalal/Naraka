package com.yummy.naraka.neoforge.data;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.data.NarakaDatapackProvider;
import com.yummy.naraka.data.worldgen.features.NarakaFeatures;
import com.yummy.naraka.data.worldgen.placement.NarakaPlacements;
import com.yummy.naraka.neoforge.init.NeoForgeBiomeModificationRegistry;
import net.minecraft.core.Cloner;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryDataLoader;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@EventBusSubscriber(modid = NarakaMod.MOD_ID)
public class NarakaDataGenerator {
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.FEATURE, NarakaFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, NarakaPlacements::bootstrap)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, NeoForgeBiomeModificationRegistry::bootstrap);

    private static Cloner.Factory createCloner() {
        Cloner.Factory cloner = new Cloner.Factory();
        RegistryDataLoader.WORLD_REGISTRIES.forEach(registryData -> registryData.runWithArguments(cloner::addCodec));
        RegistryDataLoader.RELOADABLE_REGISTRIES.forEach(registryData -> registryData.runWithArguments(cloner::addCodec));
        return cloner;
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Server event) {
        NarakaMod.isDataGeneration = true;

        event.addProvider((output, registries) -> new NarakaDatapackProvider(
                        output, "neoforge world",
                        RegistryDataLoader.WORLD_REGISTRIES,
                        NarakaDatapackProvider.createLookup(
                                registries,
                                BUILDER,
                                NarakaDataGenerator::createCloner
                        )
                )
        );
    }


}
