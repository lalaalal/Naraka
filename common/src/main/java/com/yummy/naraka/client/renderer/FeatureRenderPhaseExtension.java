package com.yummy.naraka.client.renderer;

import com.yummy.naraka.client.RenderTypeGroup;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;

public interface FeatureRenderPhaseExtension {
    static FeatureRenderPhaseExtension naraka$cast(SubmitNodeCollection submitNodeCollection) {
        return (FeatureRenderPhaseExtension) submitNodeCollection;
    }

    SimpleFeatureRenderPhase naraka$getPhase(RenderTypeGroup renderTypeGroup);
}
