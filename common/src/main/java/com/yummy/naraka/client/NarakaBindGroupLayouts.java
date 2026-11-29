package com.yummy.naraka.client;

import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.UniformType;

public class NarakaBindGroupLayouts {
    public static final BindGroupLayout MASK_SAMPLER = BindGroupLayout.builder().withUniform("MaskSampler", UniformType.COMBINED_IMAGE_SAMPLER).build();
    public static final BindGroupLayout BLOOM_SAMPLER = BindGroupLayout.builder().withUniform("BloomSampler", UniformType.COMBINED_IMAGE_SAMPLER).build();
}
