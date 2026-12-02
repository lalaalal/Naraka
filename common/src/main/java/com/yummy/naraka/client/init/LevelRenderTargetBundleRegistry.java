package com.yummy.naraka.client.init;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.yummy.naraka.client.renderer.NarakaRenderTargets;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public abstract class LevelRenderTargetBundleRegistry {
    private static final Map<Identifier, Function<NarakaRenderTargets, RenderTarget>> REGISTRY = new HashMap<>();

    public static void register(Identifier id, Function<NarakaRenderTargets, RenderTarget> renderTargetResolver) {
        REGISTRY.put(id, renderTargetResolver);
    }

    public static Set<Identifier> keys() {
        return REGISTRY.keySet();
    }

    public static RenderTarget resolve(Identifier id, NarakaRenderTargets targets) {
        return REGISTRY.get(id).apply(targets);
    }
}
