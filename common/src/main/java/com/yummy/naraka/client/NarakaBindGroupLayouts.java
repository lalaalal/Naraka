package com.yummy.naraka.client;

import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.UniformType;

public class NarakaBindGroupLayouts {
    public static final BindGroupLayout BLOOM_COMPOSITE_LAYOUT = BindGroupLayout.builder()
            .withUniform("MaskSampler", UniformType.COMBINED_IMAGE_SAMPLER)
            .withUniform("BloomSampler", UniformType.COMBINED_IMAGE_SAMPLER)
            .withUniform("BloomConfig", UniformType.UNIFORM_BUFFER)
            .build();
}
