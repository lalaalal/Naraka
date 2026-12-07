package com.yummy.naraka.client;

import net.minecraft.client.renderer.RenderType;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;

public class RenderTypeGroup implements Iterable<RenderType> {
    private static final Set<RenderTypeGroup> GROUPS = new HashSet<>();

    public static final RenderTypeGroup RYOIKI_MASK = create();
    public static final RenderTypeGroup BLOOM_MASK = create();
    public static final RenderTypeGroup LONGINUS = create();

    private final Set<RenderType> renderTypes = new HashSet<>();

    private static RenderTypeGroup create() {
        RenderTypeGroup group = new RenderTypeGroup();
        GROUPS.add(group);
        return group;
    }

    public static Optional<RenderTypeGroup> get(RenderType renderType) {
        for (RenderTypeGroup group : GROUPS) {
            if (group.contains(renderType))
                return Optional.of(group);
        }
        return Optional.empty();
    }

    public void add(RenderType renderType) {
        renderTypes.add(renderType);
    }

    public boolean contains(RenderType renderType) {
        return renderTypes.contains(renderType);
    }

    @Override
    public Iterator<RenderType> iterator() {
        return renderTypes.iterator();
    }
}
