package com.yummy.naraka.client.init;

import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.Set;

public abstract class LevelRenderTargetBundleRegistry {
    private static final Set<Identifier> REGISTRY = new HashSet<>();

    public static void register(Identifier id) {
        REGISTRY.add(id);
    }

    public static Set<Identifier> get() {
        return REGISTRY;
    }
}
