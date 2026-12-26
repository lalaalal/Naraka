package com.yummy.naraka.fabric.data;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.data.NarakaDatapackProvider;
import com.yummy.naraka.fabric.data.lang.ChineseLanguageProvider;
import com.yummy.naraka.fabric.data.lang.DefaultLanguageProvider;
import com.yummy.naraka.fabric.data.lang.JapaneseLanguageProvider;
import com.yummy.naraka.fabric.data.loot.NarakaBlockLootProvider;
import com.yummy.naraka.fabric.data.loot.NarakaEntityLootProvider;
import com.yummy.naraka.fabric.data.tags.*;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.Cloner;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataProvider;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class NarakaDataGenerator implements DataGeneratorEntrypoint {
    @Nullable
    private CompletableFuture<HolderLookup.Provider> patched;

    private static Cloner.Factory createCloner() {
        Cloner.Factory cloner = new Cloner.Factory();
        DynamicRegistries.getWorldRegistries().forEach(registryData -> registryData.runWithArguments(cloner::addCodec));
        DynamicRegistries.getReloadableRegistries().forEach(registryData -> registryData.runWithArguments(cloner::addCodec));

        return cloner;
    }

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        NarakaMod.isDataGeneration = true;
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

        NarakaDatapackProvider worldDatapackProvider = pack.addProvider(
                (output, registriesFuture) -> NarakaDatapackProvider.forWorldLookup(
                        output,
                        registriesFuture,
                        NarakaDataGenerator::createCloner
                )
        );
        NarakaDatapackProvider reloadableDatapackProvider = pack.addProvider(
                (output, _) -> NarakaDatapackProvider.forReloadableLookup(
                        output,
                        worldDatapackProvider.patched(),
                        NarakaDataGenerator::createCloner
                )
        );
        patched = reloadableDatapackProvider.patched();

        DefaultLanguageProvider.add(pack);
        JapaneseLanguageProvider.add(pack);
        ChineseLanguageProvider.add(pack);
        pack.addProvider(NarakaModelProvider::new);

        pack.addProvider(NarakaEquipmentAssetProvider::new);
        pack.addProvider(NarakaBlockLootProvider::new);
        pack.addProvider(NarakaEntityLootProvider::new);
        pack.addProvider(NarakaBlockTagsProvider::new);
        pack.addProvider(NarakaItemTagsProvider::new);
        pack.addProvider(NarakaEntityTypeTagsProvider::new);
        pack.addProvider(patched(NarakaLevelStemProvider::new));
        pack.addProvider(patched(NarakaBiomeTagsProvider::new));
        pack.addProvider(patched(NarakaDamageTypeTagsProvider::new));
        pack.addProvider(patched(NarakaPlacementTagsProvider::new));
        pack.addProvider(patched(NarakaStructureSetsTagProvider::new));
        pack.addProvider(patched(NarakaMobEffectTagsProvider::new));
        pack.addProvider(patched(NarakaVillagerTradesTagsProvider::new));
    }

    private <T extends DataProvider> FabricDataGenerator.Pack.Factory<T> patched(FabricDataGenerator.Pack.RegistryDependentFactory<T> factory) {
        return output -> {
            if (patched == null)
                throw new IllegalStateException();
            return factory.create(output, patched);
        };
    }
}
