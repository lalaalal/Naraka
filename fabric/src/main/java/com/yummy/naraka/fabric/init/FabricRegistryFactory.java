package com.yummy.naraka.fabric.init;

import com.yummy.naraka.core.registries.RegistryFactory;
import net.fabricmc.fabric.api.client.registry.v0.FabricClientRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public final class FabricRegistryFactory implements RegistryFactory {
    @Override
    public <T> Registry<T> createForCommon(ResourceKey<Registry<T>> key) {
        return FabricRegistryBuilder.create(key)
                .attribute(RegistryAttribute.SYNCED)
                .buildAndRegister();
    }

    @Override
    public <T> Registry<T> createForClient(ResourceKey<Registry<T>> key) {
        return FabricClientRegistryBuilder.create(key)
                .buildAndRegister();
    }
}
