package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.FeatureRenderPhaseExtension;
import com.yummy.naraka.client.util.IrisCompat;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;

@Mixin(SubmitNodeCollection.class)
public abstract class SubmitNodeCollectionMixin implements FeatureRenderPhaseExtension {
    @Shadow
    @Mutable
    @Final
    private List<FeatureRenderPhase<?>> allPhases;

    @Unique
    private final Map<RenderTypeGroup, SimpleFeatureRenderPhase> naraka$phases = new HashMap<>();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void includeRyoikiMask(boolean useImprovedTransparency, TranslucentFeatureRenderPhase seeThrough, CallbackInfo ci) {
        List<FeatureRenderPhase<?>> extended = new ArrayList<>(allPhases);
        RenderTypeGroup.stream().forEach(renderTypeGroup -> {
            SimpleFeatureRenderPhase phase = new SimpleFeatureRenderPhase();
            naraka$phases.put(renderTypeGroup, phase);
            extended.add(phase);
        });
        allPhases = Collections.unmodifiableList(extended);
    }

    @Override
    public SimpleFeatureRenderPhase naraka$getPhase(RenderTypeGroup renderTypeGroup) {
        return naraka$phases.get(renderTypeGroup);
    }

    @Unique
    private Optional<RenderTypeGroup> naraka$findMatch(RenderType renderType) {
        return RenderTypeGroup.stream()
                .filter(renderTypeGroup -> renderTypeGroup.contains(renderType))
                .findAny();
    }

    @Inject(method = "submitModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;waterMask()Lnet/minecraft/client/renderer/rendertype/RenderType;"), cancellable = true)
    private <S> void submitNarakaPhasesOnModel(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, int lightCoords, int overlayCoords, int tintedColor, @Nullable UvMapping uvMapping, int outlineColor, CallbackInfo ci, @Local(name = "submit") ModelFeatureRenderer.Submit<S> submit) {
        naraka$findMatch(IrisCompat.unwrapIrisRenderType(renderType)).ifPresent(renderTypeGroup -> {
            naraka$getPhase(renderTypeGroup).submit(submit);
            ci.cancel();
        });
    }

    @Inject(method = "submitCustomGeometry", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderType;isOutline()Z"), cancellable = true)
    private void submitNarakaPhasesOnCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer, CallbackInfo ci, @Local(name = "submit") CustomFeatureRenderer.Submit submit) {
        naraka$findMatch(IrisCompat.unwrapIrisRenderType(renderType)).ifPresent(renderTypeGroup -> {
            naraka$getPhase(renderTypeGroup).submit(submit);
            ci.cancel();
        });
    }
}
