package com.yummy.naraka.mixin.iris;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.NarakaRenderComponentAccess;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import net.irisshaders.iris.pathways.HandRenderer;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

@Mixin(HandRenderer.class)
public abstract class IrisHandRendererMixin {
    @Inject(method = {"renderSolid"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;close()V"))
    private void blitLonginus(Matrix4fc modelMatrix, float tickDelta, Camera camera, CameraRenderState cameraState, GameRenderer gameRenderer, WorldRenderingPipeline pipeline, CallbackInfo ci, @Local(name = "frame") FeatureRenderDispatcher.PreparedFrame frame) {
        RenderTarget mainTarget = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        RenderTarget renderTarget = NarakaRenderComponentAccess.naraka$get().naraka$getRenderTargets().longinus;
        NarakaPreparedFrameExtension narakaPreparedFrameExtension = NarakaPreparedFrameExtension.naraka$cast(frame);
        Objects.requireNonNull(renderTarget.getColorTextureView());
        Objects.requireNonNull(mainTarget.getDepthTextureView());

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Longinus", RenderPassLayouts.COLOR_DEPTH, renderTarget.getColorTextureView(), Optional.of(LevelRenderer.ZERO_CLEAR_COLOR), mainTarget.getDepthTextureView(), OptionalDouble.empty())
        ) {
            RenderSystem.bindDefaultUniforms(renderPass);
            narakaPreparedFrameExtension.naraka$executePhase(renderPass, RenderTypeGroup.LONGINUS);
        }
    }
}
