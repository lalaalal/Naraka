package com.yummy.naraka.client.renderer.uniform;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.core.posteffects.NarakaDynamicPostEffectTypes;
import com.yummy.naraka.core.posteffects.RadialBlurConfig;
import com.yummy.naraka.util.interpolation.Interpolation;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;

public class RadialBlurUniformLayout extends UniformLayout<RadialBlurConfig> {
    public static final int UBO_SIZE = new Std140SizeCalculator()
            .putFloat()
            .putFloat()
            .putInt()
            .get();

    private RadialBlurConfig config = RadialBlurConfig.ZERO;

    private float startIntensity;
    private float startZoom;
    private float intensity;
    private float zoom;

    public RadialBlurUniformLayout() {
        super(NarakaDynamicPostEffectTypes.RADIAL_BLUR.get(), "RadialBlurConfig", UBO_SIZE);
    }

    @Override
    protected void prepare(RadialBlurConfig config) {
        this.config = config;
        this.startIntensity = Math.max(config.startIntensity().orElse(intensity), 0);
        this.startZoom = Math.max(config.startZoom().orElse(zoom - 1), 0);
    }

    @Override
    protected void update(float tick) {
        float alpha = tick / config.duration();
        this.intensity = Interpolation.interpolate(alpha, startIntensity, config.endIntensity(), config.easing()) * NarakaConfig.CLIENT.radialBlurMultiplier.getValue();
        this.zoom = 1 + Interpolation.interpolate(alpha, startZoom, config.endZoom(), config.easing()) * NarakaConfig.CLIENT.radialBlurMultiplier.getValue();
    }

    @Override
    protected ByteBuffer getBuffer(MemoryStack stack) {
        return Std140Builder.onStack(stack, UBO_SIZE)
                .putFloat(intensity)
                .putFloat(zoom)
                .putInt(config.blurSamples())
                .get();
    }
}
