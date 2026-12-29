package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.yummy.naraka.client.renderer.LonginusRenderer;
import com.yummy.naraka.client.renderer.NarakaRenderComponentAccess;
import com.yummy.naraka.client.renderer.RyoikiMaskRenderer;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import com.yummy.naraka.client.renderer.uniform.UniformLayoutRegistry;
import com.yummy.naraka.client.util.IrisCompat;
import com.yummy.naraka.core.posteffects.NarakaPostEffects;
import com.yummy.naraka.world.entity.data.GlidingBoost;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = GameRenderer.class, priority = 1500)
public abstract class GameRendererMixin {
    @Shadow
    @Final
    private GameRenderState gameRenderState;

    @Shadow
    @Final
    private RenderTarget hud3DTarget;

    @Shadow
    @Final
    private RenderTarget mainRenderTarget;

    @Shadow
    @Final
    private List<Identifier> requestedPostEffects;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private final UniformLayoutRegistry naraka$uniformLayoutRegistry = new UniformLayoutRegistry();

    @Inject(method = "update", at = @At("RETURN"))
    private void updateGlidingBlurEffect(DeltaTracker deltaTracker, CallbackInfo ci) {
        if (minecraft.player != null && GlidingBoost.get(minecraft.player).shouldUseRadialBlurEffect()) {
            requestedPostEffects.add(NarakaPostEffects.RADIAL_BLUR);
        }
    }

    @Inject(method = "extract", at = @At("RETURN"))
    private void extractPostEffectUniform(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo ci) {
        AvatarRenderState avatarRenderState = gameRenderState.levelRenderState.playerRenderState.avatarRenderState;
        if (avatarRenderState != null)
            naraka$uniformLayoutRegistry.extract(avatarRenderState.ageInTicks, gameRenderState.requestedPostEffects);
    }

    @Inject(method = "render3dHud", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lcom/mojang/renderpearl/api/textures/GpuTextureView;)V"))
    private void executeDelayedNarakaRenderTargets(CallbackInfo ci) {
        NarakaRenderComponentAccess narakaRenderComponents = NarakaRenderComponentAccess.naraka$get();
        narakaRenderComponents.naraka$getBloomRenderer().executeBloomComposite(mainRenderTarget);
        narakaRenderComponents.naraka$getLonginusRenderer().executeBlitLonginus(mainRenderTarget);
    }

    @Inject(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout;Lcom/mojang/renderpearl/api/textures/GpuTextureView;[Lcom/mojang/renderpearl/api/textures/GpuTextureView;)Lcom/mojang/renderpearl/api/commands/RenderPass;"))
    private void executeLonginusInHand(CallbackInfo ci, @Local(name = "frame") FeatureRenderDispatcher.PreparedFrame frame) {
        if (!IrisCompat.isShaderPackInUse()) {
            NarakaRenderComponentAccess narakaRenderComponents = NarakaRenderComponentAccess.naraka$get();
            LonginusRenderer longinusRenderer = narakaRenderComponents.naraka$getLonginusRenderer();
            longinusRenderer.executeLonginus(NarakaPreparedFrameExtension.naraka$cast(frame), mainRenderTarget);
            longinusRenderer.executeBlitLonginus(mainRenderTarget);
        }
    }

    @Inject(method = "close", at = @At("RETURN"))
    public void onClose(CallbackInfo ci) {
        naraka$uniformLayoutRegistry.close();
    }

    @Inject(method = "integrate3DHudDepth", at = @At("RETURN"))
    private void clearHandMask(CallbackInfo ci) {
        NarakaRenderComponentAccess narakaRenderComponents = NarakaRenderComponentAccess.naraka$get();
        RyoikiMaskRenderer ryoikiMaskRenderer = narakaRenderComponents.naraka$getRyoikiMaskRenderer();

        ryoikiMaskRenderer.clearHandMask("Ryoiki Mask", hud3DTarget.getDepthTextureView());
        ryoikiMaskRenderer.clearHandMask("Longinus", narakaRenderComponents.naraka$getRenderTargets().longinus.getColorTextureView());
    }
}
