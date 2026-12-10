package com.yummy.naraka.neoforge.init;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.core.registries.HolderProxy;
import com.yummy.naraka.core.registries.RegistryProxy;
import com.yummy.naraka.core.registries.RegistryProxyProvider;
import com.yummy.naraka.neoforge.NarakaEventBus;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class NeoForgeRegistryProxyProvider extends RegistryProxyProvider implements NarakaEventBus {
    private static final Map<ResourceKey<? extends Registry<?>>, Registry<?>> narakaRegistries = new HashMap<>();

    public static <T> void addNarakaRegistry(ResourceKey<Registry<T>> key, Registry<T> registry) {
        narakaRegistries.put(key, registry);
    }

    @Override
    protected <T> RegistryProxy<T> create(ResourceKey<Registry<T>> key) {
        return new NeoForgeRegistryProxy<>(key);
    }

    protected class NeoForgeRegistryProxy<T> implements RegistryProxy<T> {
        private final DeferredRegister<T> registry;

        public NeoForgeRegistryProxy(ResourceKey<Registry<T>> registryKey) {
            registry = DeferredRegister.create(registryKey, NarakaMod.MOD_ID);
        }

        @SuppressWarnings("unchecked")
        @Override
        public Registry<T> getRegistry() {
            Registry<T> result = RegistryProxy.super.getRegistry();
            if (result == null)
                return (Registry<T>) narakaRegistries.get(getRegistryKey());
            return result;
        }

        @Override
        public ResourceKey<? extends Registry<T>> getRegistryKey() {
            return registry.getRegistryKey();
        }

        @Override
        public <V extends T> HolderProxy<T, V> register(String name, Supplier<? extends V> value) {
            return register(NarakaMod.identifier(name), value);
        }

        @Override
        public <V extends T> HolderProxy<T, V> register(Identifier id, Supplier<? extends V> value) {
            registry.register(id.getPath(), value);
            return createHolder(id);
        }

        @Override
        public void onRegistrationFinished() {
            registry.register(NARAKA_BUS);
        }
    }
}
