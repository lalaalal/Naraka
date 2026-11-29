package com.yummy.naraka.client.renderer.feature;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.yummy.naraka.client.renderer.NarakaRenderPhases;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.resources.Identifier;

public interface NarakaPreparedFrameExtension {
    static NarakaPreparedFrameExtension naraka$cast(FeatureRenderDispatcher.PreparedFrame frame) {
        return (NarakaPreparedFrameExtension) frame;
    }

    boolean naraka$hasAnyBloom();

    void naraka$executePhase(RenderPass renderPass, Identifier phaseId);

    default void naraka$executeRyoikiMask(RenderPass renderPass) {
        naraka$executePhase(renderPass, NarakaRenderPhases.RYOIKI_MASK);
    }

    default void naraka$executeBloomMask(RenderPass renderPass) {
        naraka$executePhase(renderPass, NarakaRenderPhases.BLOOM_MASK);
    }
}
