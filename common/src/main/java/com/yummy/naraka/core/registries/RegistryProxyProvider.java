package com.yummy.naraka.core.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Singleton class provides {@link RegistryProxy}<br>
 */
public abstract class RegistryProxyProvider {
    private final Map<ResourceKey<? extends Registry<?>>, RegistryProxy<?>> registryProxyMap = new HashMap<>();

    protected RegistryProxyProvider() {
    }

    /**
     * Create default {@link RegistryProxy}<br>
     *
     * @param key Registry key
     * @param <T> Registry type
     */
    protected abstract <T> RegistryProxy<T> create(ResourceKey<Registry<T>> key);

    /**
     * Add {@link RegistryProxy}
     *
     * @param proxy New {@linkplain RegistryProxy}
     * @param <T>   Registry type
     * @return Self
     */
    public <T> RegistryProxyProvider add(RegistryProxy<T> proxy) {
        registryProxyMap.put(proxy.getRegistryKey(), proxy);
        return this;
    }

    private <T> RegistryProxy<T> addAndReturn(RegistryProxy<T> proxy) {
        add(proxy);
        return proxy;
    }

    @SuppressWarnings("unchecked")
    public <T> RegistryProxy<T> getProxy(ResourceKey<Registry<T>> key) {
        RegistryProxy<?> proxy = registryProxyMap.get(key);
        if (proxy != null)
            return (RegistryProxy<T>) proxy;
        return addAndReturn(create(key));
    }

    public void forEach(Consumer<RegistryProxy<?>> consumer) {
        registryProxyMap.values().forEach(consumer);
    }
}
