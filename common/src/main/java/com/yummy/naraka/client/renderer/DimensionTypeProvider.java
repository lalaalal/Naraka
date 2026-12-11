package com.yummy.naraka.client.renderer;

import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public interface DimensionTypeProvider {
    static DimensionTypeProvider naraka$get(SkyRenderState state) {
        return (DimensionTypeProvider) state;
    }

    void naraka$setDimensionType(ResourceKey<Level> key);

    ResourceKey<Level> naraka$getDimensionType();
}
