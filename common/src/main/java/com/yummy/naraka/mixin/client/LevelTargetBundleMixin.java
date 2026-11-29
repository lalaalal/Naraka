package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.yummy.naraka.client.init.LevelRenderTargetBundleRegistry;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;

@Mixin(LevelTargetBundle.class)
public abstract class LevelTargetBundleMixin {
    @Shadow
    @Final
    @Mutable
    public static Set<Identifier> MAIN_TARGETS;

    @Shadow
    @Final
    @Mutable
    public static Set<Identifier> OUTLINE_TARGETS;

    @Unique
    private final Map<Identifier, ResourceHandle<RenderTarget>> naraka$handles = new HashMap<>();

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void expandTargets(CallbackInfo ci) {
        Set<Identifier> expandedMainTargets = new HashSet<>(MAIN_TARGETS);
        expandedMainTargets.addAll(LevelRenderTargetBundleRegistry.keys());
        MAIN_TARGETS = Collections.unmodifiableSet(expandedMainTargets);

        Set<Identifier> expandedOutlineTargets = new HashSet<>(OUTLINE_TARGETS);
        expandedOutlineTargets.addAll(LevelRenderTargetBundleRegistry.keys());
        OUTLINE_TARGETS = Collections.unmodifiableSet(expandedOutlineTargets);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initializeTargets(CallbackInfo ci) {
        for (Identifier id : LevelRenderTargetBundleRegistry.keys())
            naraka$handles.put(id, ResourceHandle.invalid());
    }

    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void getCustomHandle(Identifier id, CallbackInfoReturnable<ResourceHandle<RenderTarget>> cir) {
        if (naraka$handles.containsKey(id)) {
            cir.cancel();
            cir.setReturnValue(naraka$handles.get(id));
        }
    }

    @Inject(method = "replace", at = @At("HEAD"), cancellable = true)
    private void replaceHandle(Identifier id, ResourceHandle<RenderTarget> handle, CallbackInfo ci) {
        if (naraka$handles.containsKey(id)) {
            ci.cancel();
            naraka$handles.put(id, handle);
        }
    }

    @Inject(method = "clear", at = @At("RETURN"))
    private void clearHandles(CallbackInfo ci) {
        naraka$handles.replaceAll((_, _) -> ResourceHandle.invalid());
    }
}
