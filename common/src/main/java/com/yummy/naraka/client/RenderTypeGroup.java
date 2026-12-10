package com.yummy.naraka.client;

import com.yummy.naraka.NarakaMod;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

public class RenderTypeGroup {
    private static final Map<Identifier, RenderTypeGroup> REGISTRY = new HashMap<>();

    public static final RenderTypeGroup LONGINUS = new RenderTypeGroup(NarakaMod.identifier("longinus"));
    public static final RenderTypeGroup BLOOM_MASK = new RenderTypeGroup(NarakaMod.identifier("bloom_mask"));
    public static final RenderTypeGroup RYOIKI_MASK = new RenderTypeGroup(NarakaMod.identifier("ryoiki_mask"));

    private final Identifier id;
    private final Set<RenderType> renderTypes = new HashSet<>();
    private final Map<Identifier, RenderType> parameterizedRenderTypes = new HashMap<>();

    public static Set<Identifier> keys() {
        return REGISTRY.keySet();
    }

    public static Stream<RenderTypeGroup> stream() {
        return REGISTRY.values().stream();
    }

    public RenderTypeGroup(Identifier id) {
        this.id = id;
        REGISTRY.put(id, this);
    }

    public Identifier getId() {
        return id;
    }

    public boolean contains(RenderType renderType) {
        return renderTypes.contains(renderType);
    }

    public RenderType register(RenderType renderType) {
        renderTypes.add(renderType);
        return renderType;
    }

    public Function<Identifier, RenderType> memoize(Function<Identifier, RenderType> factory) {
        return identifier -> {
            return parameterizedRenderTypes.computeIfAbsent(identifier, factory.andThen(this::register));
        };
    }
}
