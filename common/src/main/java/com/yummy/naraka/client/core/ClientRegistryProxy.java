package com.yummy.naraka.client.core;

import com.yummy.naraka.client.NarakaClientServices;
import com.yummy.naraka.core.registries.HolderProxy;
import com.yummy.naraka.core.registries.RegistryProxy;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Consumer;
import java.util.function.Supplier;

public interface ClientRegistryProxy {
    static <T, V extends T> HolderProxy<T, V> register(ResourceKey<Registry<T>> registryKey, String name, Supplier<V> value) {
        return NarakaClientServices.REGISTRY_PROXY_PROVIDER.getProxy(registryKey)
                .register(name, value);
    }

    static <T, V extends T> HolderProxy<T, V> register(ResourceKey<Registry<T>> registryKey, Identifier id, Supplier<? extends V> value) {
        return NarakaClientServices.REGISTRY_PROXY_PROVIDER.getProxy(registryKey)
                .register(id, value);
    }

    static <T, V extends T> HolderProxy<T, V> register(ResourceKey<T> key, Supplier<V> value) {
        return NarakaClientServices.REGISTRY_PROXY_PROVIDER.getProxy(key.registryKey())
                .register(key.identifier(), value);
    }

    static void forEach(Consumer<RegistryProxy<?>> consumer) {
        NarakaClientServices.REGISTRY_PROXY_PROVIDER.forEach(consumer);
    }
}
