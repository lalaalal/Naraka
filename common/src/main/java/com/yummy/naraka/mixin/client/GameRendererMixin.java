package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.yummy.naraka.client.NarakaRenderPipelines;
import com.yummy.naraka.client.renderer.NarakaRenderTargets;
import com.yummy.naraka.client.renderer.RenderTargetsAccess;
import com.yummy.naraka.client.renderer.uniform.UniformLayoutRegistry;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.world.entity.data.DynamicPostEffectHelper;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalInt;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private CrossFrameResourcePool resourcePool;

    @Unique
    private List<Identifier> naraka$dynamicPostEffects = List.of();

    @Unique
    private final UniformLayoutRegistry naraka$uniformLayoutRegistry = new UniformLayoutRegistry();

    @Shadow
    public abstract Camera getMainCamera();

    @SuppressWarnings("deprecation")
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V", shift = At.Shift.AFTER))
    private void dynamicPostEffect(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo ci) {
        for (Identifier dynamicPostEffect : naraka$dynamicPostEffects) {
            PostChain postChain = this.minecraft.getShaderManager().getPostChain(dynamicPostEffect, LevelTargetBundle.MAIN_TARGETS);
            if (postChain != null) {
                postChain.process(this.minecraft.getMainRenderTarget(), this.resourcePool);
            }
        }
    }

    @Inject(method = "extract", at = @At("RETURN"))
    public void extractPostEffectUniform(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo ci) {
        Entity entity = getMainCamera().entity();
        if (entity instanceof Player player) {
            float ageInTicks = entity.tickCount + deltaTracker.getGameTimeDeltaPartialTick(true);
            naraka$dynamicPostEffects = DynamicPostEffectHelper.get(player);
            naraka$uniformLayoutRegistry.extract(ageInTicks, naraka$dynamicPostEffects);
        }
    }

    @Inject(method = "close", at = @At("RETURN"))
    public void onClose(CallbackInfo ci) {
        naraka$uniformLayoutRegistry.close();
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lorg/joml/Matrix4fc;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZLnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;)V", shift = At.Shift.AFTER))
    private void executeNarakaRenderTargets(DeltaTracker deltaTracker, CallbackInfo ci) {
        RenderTarget mainTarget = this.minecraft.getMainRenderTarget();
        NarakaRenderTargets narakaRenderTargets = RenderTargetsAccess.naraka$get();
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Objects.requireNonNull(mainTarget.getColorTextureView());
        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Bloom Composite", mainTarget.getColorTextureView(), OptionalInt.empty(), null, OptionalDouble.empty())
        ) {
            renderPass.bindTexture("MaskSampler", narakaRenderTargets.bloomMask.getColorTextureView(), sampler);
            renderPass.bindTexture("BloomSampler", narakaRenderTargets.kawase[0].getColorTextureView(), sampler);
            renderPass.setPipeline(NarakaRenderPipelines.BLOOM_COMPOSITE);
            renderPass.draw(0, 3);
        }

        narakaRenderTargets.longinus.blitAndBlendToTexture(mainTarget.getColorTextureView());
        narakaRenderTargets.longinusCutout.blitAndBlendToTexture(mainTarget.getColorTextureView());
    }

    @Inject(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V", shift = At.Shift.AFTER))
    private void afterRenderItemInHand(CameraRenderState cameraState, float deltaPartialTick, Matrix4fc modelViewMatrix, CallbackInfo ci) {
        naraka$clearHandMask("Ryoiki Mask", RenderTargetsAccess.naraka$get().ryoikiMask);
        NarakaRenderUtils.endNarakaBatchesAndBlit();
    }

    @Unique
    private void naraka$clearHandMask(String name, RenderTarget renderTarget) {
        if (renderTarget.getColorTextureView() == null)
            return;
        RenderTarget mainTarget = this.minecraft.getMainRenderTarget();
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Clear hand from " + name, renderTarget.getColorTextureView(), OptionalInt.empty())) {
            renderPass.bindTexture("InSampler", mainTarget.getDepthTextureView(), sampler);
            renderPass.setPipeline(NarakaRenderPipelines.CLEAR_HAND_MASK);
            renderPass.draw(0, 3);
        }
    }
}
