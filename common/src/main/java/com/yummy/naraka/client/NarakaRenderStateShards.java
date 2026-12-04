package com.yummy.naraka.client;

import com.yummy.naraka.client.renderer.RenderTargetsAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;

public class NarakaRenderStateShards {
    public static final RenderStateShard.OutputStateShard RYOIKI_MASK_TARGET = new RenderStateShard.OutputStateShard(
            "ryoiki_mask_target",
            () -> RenderTargetsAccess.naraka$get().ryoikiMask.bindWrite(false),
            () -> Minecraft.getInstance().getMainRenderTarget().bindWrite(false)
    );

    public static final RenderStateShard.OutputStateShard BLOOM_MASK_TARGET = new RenderStateShard.OutputStateShard(
            "bloom_mask_target",
            () -> RenderTargetsAccess.naraka$get().bloomMask.bindWrite(false),
            () -> Minecraft.getInstance().getMainRenderTarget().bindWrite(false)
    );
}
