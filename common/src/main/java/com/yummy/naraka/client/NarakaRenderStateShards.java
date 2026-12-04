package com.yummy.naraka.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.yummy.naraka.client.renderer.RenderTargetsAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;

import java.util.function.Supplier;

public class NarakaRenderStateShards {
    public static final RenderStateShard.OutputStateShard RYOIKI_MASK_TARGET = createSimple("ryoiki_mask_target", () -> RenderTargetsAccess.naraka$get().ryoikiMask);
    public static final RenderStateShard.OutputStateShard BLOOM_MASK_TARGET = createSimple("bloom_mask_target", () -> RenderTargetsAccess.naraka$get().bloomMask);
    public static final RenderStateShard.OutputStateShard LONGINUS_TARGET = createSimple("longinus", () -> RenderTargetsAccess.naraka$get().longinus);

    private static RenderStateShard.OutputStateShard createSimple(String name, Supplier<RenderTarget> renderTarget) {
        return new RenderStateShard.OutputStateShard(
                name,
                () -> renderTarget.get().bindWrite(false),
                () -> Minecraft.getInstance().getMainRenderTarget().bindWrite(false)
        );
    }
}
