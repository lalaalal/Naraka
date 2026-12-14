package com.yummy.naraka.client.renderer.uniform;

import com.yummy.naraka.core.posteffects.GlitchConfig;
import com.yummy.naraka.core.posteffects.NarakaDynamicPostEffectTypes;
import com.yummy.naraka.util.interpolation.EasingFunction;
import com.yummy.naraka.util.interpolation.Interpolation;
import org.joml.Vector2fc;

public class GlitchUniformLayout extends UniformLayout<GlitchConfig> {
    private static final EasingFunction INTENSITY_EASING = EasingFunction.EASE_OUT.roundTrip(EasingFunction.EASE_OUT);

    private GlitchConfig config = GlitchConfig.DEFAULT;
    private final UniformBuffer<Float> intensity = register(UniformBuffer.createFloat("intensity"));
    private final UniformBuffer<Float> maxGlitchChance = register(UniformBuffer.createFloat("maxGlitchChance"));
    private final UniformBuffer<Vector2fc> minGridSize = register(UniformBuffer.createVector2f("minGridSize"));
    private final UniformBuffer<Vector2fc> maxGridSize = register(UniformBuffer.createVector2f("maxGridSize"));

    public GlitchUniformLayout() {
        super(NarakaDynamicPostEffectTypes.GLITCH.get(), "GlitchConfig");
    }

    @Override
    protected void prepare(GlitchConfig config) {
        this.config = config;
    }

    @Override
    protected void update(float tick) {
        float delta = Math.clamp(tick / config.duration(), 0, 1);
        intensity.storeValue(Interpolation.interpolate(delta, 0, 1, INTENSITY_EASING));
        maxGlitchChance.storeValue(config.maxGlitchChance());
        minGridSize.storeValue(config.minGridSize());
        maxGridSize.storeValue(config.maxGridSize());
    }
}
