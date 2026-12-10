package com.yummy.naraka.core.registries;

import com.yummy.naraka.service.NarakaServices;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface RegistryFactory {
    static <T> Registry<T> create(ResourceKey<Registry<T>> key) {
        return NarakaServices.REGISTRY_FACTORY.createForCommon(key);
    }

    <T> Registry<T> createForCommon(ResourceKey<Registry<T>> key);

    <T> Registry<T> createForClient(ResourceKey<Registry<T>> key);
}