package com.yummy.naraka.client.renderer.uniform;

import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.core.posteffects.ChromaticAberrationConfig;
import com.yummy.naraka.core.posteffects.NarakaDynamicPostEffectTypes;
import com.yummy.naraka.util.interpolation.Interpolation;
import net.minecraft.util.Mth;

public class ChromaticAberrationUniformLayout extends UniformLayout<ChromaticAberrationConfig> {
    private ChromaticAberrationConfig config = ChromaticAberrationConfig.ZERO;
    private final UniformBuffer<Float> time = register(UniformBuffer.createFloat("time"));
    private final UniformBuffer<Float> intensity = register(UniformBuffer.createFloat("intensity"));
    private final UniformBuffer<Float> distortion = register(UniformBuffer.createFloat("distortion"));
    private final UniformBuffer<Float> zoom = register(UniformBuffer.createFloat("zoom"));

    public ChromaticAberrationUniformLayout() {
        super(NarakaDynamicPostEffectTypes.CHROMATIC_ABERRATION.getConcreteValue(), "ChromaticAberrationConfig");
    }

    @Override
    protected void prepare(ChromaticAberrationConfig config) {
        this.config = config;
    }

    @Override
    protected void update(float time) {
        float t = Mth.clamp(time / config.duration(), 0, 1);
        float multiplier = NarakaConfig.CLIENT.chromaticAberrationMultiplier.getValue();
        this.time.storeValue(time);
        this.intensity.storeValue(Interpolation.FLOAT_EASE_OUT.apply(t, config.intensity() * multiplier, 0));
        this.distortion.storeValue(Interpolation.FLOAT_EASE_OUT.apply(t, config.distortion() * multiplier, 0));
        this.zoom.storeValue(Interpolation.FLOAT_EASE_OUT.apply(t, config.zoom() * multiplier, 0));
    }
}
