package com.yummy.naraka.client.renderer.uniform;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.yummy.naraka.core.posteffects.GlitchConfig;
import com.yummy.naraka.core.posteffects.NarakaDynamicPostEffectTypes;
import com.yummy.naraka.util.interpolation.EasingFunction;
import com.yummy.naraka.util.interpolation.Interpolation;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;

public class GlitchUniformLayout extends UniformLayout<GlitchConfig> {
    private static final EasingFunction INTENSITY_EASING = EasingFunction.EASE_OUT.roundTrip(EasingFunction.EASE_OUT);

    private static final int UBO_SIZE = new Std140SizeCalculator()
            .putFloat()
            .putFloat()
            .putVec2()
            .putVec2()
            .get();

    private GlitchConfig config = GlitchConfig.DEFAULT;
    private float intensity;

    public GlitchUniformLayout() {
        super(NarakaDynamicPostEffectTypes.GLITCH.get(), "GlitchConfig", UBO_SIZE);
    }

    @Override
    protected void prepare(GlitchConfig config) {
        this.config = config;
    }

    @Override
    protected void update(float tick) {
        float delta = Math.clamp(tick / config.duration(), 0, 1);
        intensity = Interpolation.interpolate(delta, 0, 1, INTENSITY_EASING);
    }

    @Override
    protected ByteBuffer getBuffer(MemoryStack stack) {
        return Std140Builder.onStack(stack, UBO_SIZE)
                .putFloat(intensity)
                .putFloat(config.maxGlitchChance())
                .putVec2(config.minGridSize())
                .putVec2(config.maxGridSize())
                .get();
    }
}
