package com.yummy.naraka.fabric.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.pipeline.PipelineCache;
import com.yummy.naraka.fabric.client.FabricRenderPipelineRegistry;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Mixin(RenderPipelines.class)
public abstract class RenderPipelinesMixin {
    @ModifyReturnValue(method = "staticPipelinesToPrecompile", at = @At("RETURN"))
    private static Stream<PipelineCache.Key> concatNarkaPipelines(Stream<PipelineCache.Key> original) {
        return Stream.concat(original, FabricRenderPipelineRegistry.narakaRenderPipelinesToPrecompile());
    }
}
