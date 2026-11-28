package com.yummy.naraka.client.renderer;

import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.resources.Identifier;

public interface FeatureRenderPhaseExtension {
    static FeatureRenderPhaseExtension naraka$cast(SubmitNodeCollection submitNodeCollection) {
        return (FeatureRenderPhaseExtension) submitNodeCollection;
    }

    SimpleFeatureRenderPhase naraka$getPhase(Identifier id);
}
