package com.yummy.naraka.client.renderer.feature;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.yummy.naraka.client.RenderTypeGroup;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;

public interface NarakaPreparedFrameExtension {
    static NarakaPreparedFrameExtension naraka$cast(FeatureRenderDispatcher.PreparedFrame frame) {
        return (NarakaPreparedFrameExtension) frame;
    }

    boolean naraka$hasAnyBloom();

    void naraka$executePhase(RenderPass renderPass, RenderTypeGroup renderTypeGroup);
}
