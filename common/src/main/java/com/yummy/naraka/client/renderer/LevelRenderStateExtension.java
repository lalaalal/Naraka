package com.yummy.naraka.client.renderer;

import net.minecraft.client.renderer.state.level.LevelRenderState;

import java.util.List;

public interface LevelRenderStateExtension {
    static LevelRenderStateExtension naraka$cast(LevelRenderState levelRenderState) {
        return (LevelRenderStateExtension) levelRenderState;
    }

    List<HiddenOreRenderState> naraka$getHiddenOreRenderStates();

    void naraka$clearHiddenOreRenderStates();
}
