package com.yummy.naraka.mixin.iris;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.yummy.naraka.client.renderer.NarakaRenderComponentAccess;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import net.irisshaders.iris.pathways.HandRenderer;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandRenderer.class)
public abstract class IrisHandRendererMixin {
    @Inject(method = {"renderSolid"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;close()V"))
    private void blitLonginus(Matrix4fc modelMatrix, float tickDelta, Camera camera, CameraRenderState cameraState, GameRenderer gameRenderer, WorldRenderingPipeline pipeline, CallbackInfo ci, @Local(name = "frame") FeatureRenderDispatcher.PreparedFrame frame) {
        NarakaPreparedFrameExtension narakaPreparedFrameExtension = NarakaPreparedFrameExtension.naraka$cast(frame);
        RenderTarget mainTarget = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        NarakaRenderComponentAccess.naraka$get()
                .naraka$getLonginusRenderer()
                .executeLonginus(narakaPreparedFrameExtension, mainTarget);
    }
}
