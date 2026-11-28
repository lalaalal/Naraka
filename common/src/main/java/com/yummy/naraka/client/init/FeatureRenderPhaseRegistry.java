package com.yummy.naraka.client.init;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public abstract class FeatureRenderPhaseRegistry {
    private static final Map<Identifier, Predicate<RenderType>> REGISTRY = new HashMap<>();

    public static void register(Identifier id, Predicate<RenderType> predicate) {
        REGISTRY.put(id, predicate);
    }

    public static Set<Identifier> keys() {
        return REGISTRY.keySet();
    }

    public static Optional<Identifier> test(RenderType renderType) {
        for (Map.Entry<Identifier, Predicate<RenderType>> entry : REGISTRY.entrySet()) {
            if (entry.getValue().test(renderType)) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }
}
