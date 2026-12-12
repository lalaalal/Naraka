package com.yummy.naraka.client.renderer;

import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.yummy.naraka.client.init.LevelRenderTargetBundleRegistry;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class PostChainTargetBundle implements PostChain.TargetBundle {
    private ResourceHandle<RenderTarget> main;

    private final Map<Identifier, ResourceHandle<RenderTarget>> narakaRenderHandles = new HashMap<>();

    public PostChainTargetBundle(FrameGraphBuilder frame, RenderTarget mainTarget, NarakaRenderTargets narakaRenderTargets) {
        this.main = frame.importExternal("main", mainTarget);
        for (Identifier id : LevelRenderTargetBundleRegistry.keys()) {
            ResourceHandle<RenderTarget> handle = frame.importExternal(id.getPath(), LevelRenderTargetBundleRegistry.resolve(id, narakaRenderTargets));
            this.narakaRenderHandles.put(id, handle);
        }
    }

    @Override
    public void replace(Identifier id, ResourceHandle<RenderTarget> handle) {
        if (id.equals(LevelTargetBundle.MAIN_TARGET_ID)) {
            main = handle;
        } else if (narakaRenderHandles.containsKey(id)) {
            narakaRenderHandles.put(id, handle);
        }
    }

    @Override
    public @Nullable ResourceHandle<RenderTarget> get(Identifier id) {
        if (id.equals(LevelTargetBundle.MAIN_TARGET_ID)) {
            return main;
        } else {
            return narakaRenderHandles.get(id);
        }
    }
}
