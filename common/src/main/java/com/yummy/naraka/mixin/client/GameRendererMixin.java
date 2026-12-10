package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.yummy.naraka.client.NarakaRenderPipelines;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.NarakaRenderTargetExecutor;
import com.yummy.naraka.client.renderer.NarakaRenderTargets;
import com.yummy.naraka.client.renderer.RenderTargetsAccess;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import com.yummy.naraka.client.renderer.uniform.UniformLayoutRegistry;
import com.yummy.naraka.client.util.IrisCompat;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.GameRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
    @Unique
    private final UniformLayoutRegistry naraka$uniformLayoutRegistry = new UniformLayoutRegistry();

    @Inject(method = "extract", at = @At("RETURN"))
    private void extractPostEffectUniform(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo ci) {
        AvatarRenderState avatarRenderState = gameRenderState.levelRenderState.playerRenderState.avatarRenderState;
        if (avatarRenderState != null)
            naraka$uniformLayoutRegistry.extract(avatarRenderState.ageInTicks, gameRenderState.requestedPostEffects);
    }

    @Inject(method = "render3dHud", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lcom/mojang/renderpearl/api/textures/GpuTextureView;)V"))
    private void executeDelayedNarakaRenderTargets(CallbackInfo ci) {
        NarakaRenderTargetExecutor renderTargetExecutor = NarakaRenderTargetExecutor.naraka$cast(Minecraft.getInstance().levelRenderer);
        renderTargetExecutor.naraka$tryExecuteBloomComposite(mainRenderTarget);
        renderTargetExecutor.naraka$tryExecuteLonginus(mainRenderTarget);
    }

    @Inject(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout;Lcom/mojang/renderpearl/api/textures/GpuTextureView;[Lcom/mojang/renderpearl/api/textures/GpuTextureView;)Lcom/mojang/renderpearl/api/commands/RenderPass;"))
    private void executeLonginusInHand(CallbackInfo ci, @Local(name = "frame") FeatureRenderDispatcher.PreparedFrame frame) {
        if (!IrisCompat.isShaderPackInUse()) {
            NarakaRenderUtils.executeNarakaPhase("Longinus Hand", NarakaPreparedFrameExtension.naraka$cast(frame), mainRenderTarget, RenderTargetsAccess.naraka$get().longinus, RenderTypeGroup.LONGINUS);

            NarakaRenderTargetExecutor renderTargetExecutor = NarakaRenderTargetExecutor.naraka$cast(Minecraft.getInstance().levelRenderer);
            renderTargetExecutor.naraka$tryExecuteLonginus(mainRenderTarget);
        }
    }

    @Inject(method = "close", at = @At("RETURN"))
    public void onClose(CallbackInfo ci) {
        naraka$uniformLayoutRegistry.close();
    }

    @Inject(method = "integrate3DHudDepth", at = @At("RETURN"))
    private void clearHandMask(CallbackInfo ci) {
        NarakaRenderTargets narakaRenderTargets = RenderTargetsAccess.naraka$get();
        naraka$clearHandMask("Ryoiki Mask", narakaRenderTargets.ryoikiMask, hud3DTarget.getDepthTextureView());
        naraka$clearHandMask("Longinus", narakaRenderTargets.ryoikiMask, narakaRenderTargets.longinus.getColorTextureView());
    }

    @Unique
    private void naraka$clearHandMask(String name, RenderTarget renderTarget, @Nullable GpuTextureView depthTextureView) {
        if (renderTarget.getColorTextureView() == null)
            return;
        GpuSampler nearestSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Clear hand from " + name, RenderPassLayouts.COLOR_ONLY, renderTarget.getColorTextureView())) {
            renderPass.setUniform("InSampler", depthTextureView, nearestSampler);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(NarakaRenderPipelines.CLEAR_HAND_MASK, renderPass.activeSubpass()));
            renderPass.draw(3, 1, 0, 0);
        }
    }
}
