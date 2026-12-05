package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.yummy.naraka.client.NarakaShaders;
import com.yummy.naraka.client.renderer.NarakaRenderTargets;
import com.yummy.naraka.client.renderer.RenderTargetsAccess;
import com.yummy.naraka.client.renderer.uniform.UniformLayoutRegistry;
import com.yummy.naraka.util.IrisCompat;
import com.yummy.naraka.world.entity.data.DynamicPostEffectHelper;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow
    @Final
    private ResourceManager resourceManager;

    @Shadow
    @Final
    Minecraft minecraft;

    @Shadow
    @Final
    static Logger LOGGER;

    @Shadow
    public abstract Camera getMainCamera();

    @Shadow
    @Nullable
    public ShaderInstance blitShader;

    @Unique
    private final List<PostChain> naraka$dynamicPostChains = new ArrayList<>();

    @Unique
    private final UniformLayoutRegistry uniformLayoutRegistry = new UniformLayoutRegistry();

    @Unique
    private void naraka$loadEffects(List<ResourceLocation> dynamicPostEffects) {
        for (PostChain postChain : naraka$dynamicPostChains)
            postChain.close();
        naraka$dynamicPostChains.clear();

        for (ResourceLocation dynamicPostEffect : dynamicPostEffects) {
            try {
                ResourceLocation location = dynamicPostEffect.withPath(path -> "shaders/post/" + path + ".json");
                PostChain postChain = new PostChain(this.minecraft.getTextureManager(), this.resourceManager, this.minecraft.getMainRenderTarget(), location);
                postChain.resize(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
                naraka$dynamicPostChains.add(postChain);
            } catch (IOException e) {
                LOGGER.warn("Failed to load shader: {}", dynamicPostEffects, e);
            }
        }
    }

    @Inject(method = "resize", at = @At(value = "RETURN"))
    public void resizeDynamicPostEffects(int width, int height, CallbackInfo ci) {
        for (PostChain postChain : naraka$dynamicPostChains) {
            postChain.resize(width, height);
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V", shift = At.Shift.AFTER))
    private void applyDynamicPostEffects(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        if (getMainCamera().getEntity() instanceof Player player) {
            float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(true);

            List<ResourceLocation> dynamicPostEffects = DynamicPostEffectHelper.get(player);
            naraka$loadEffects(dynamicPostEffects);
            uniformLayoutRegistry.extract(player.tickCount + partialTicks, dynamicPostEffects);

            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            for (PostChain postChain : naraka$dynamicPostChains) {
                postChain.process(partialTicks);
            }
        }
    }

    @Unique
    private void naraka$drawFullScreenBuffer() {
        BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        bufferBuilder.addVertex(0.0F, 0.0F, 0.0F);
        bufferBuilder.addVertex(1.0F, 0.0F, 0.0F);
        bufferBuilder.addVertex(1.0F, 1.0F, 0.0F);
        bufferBuilder.addVertex(0.0F, 1.0F, 0.0F);
        BufferUploader.draw(bufferBuilder.buildOrThrow());
    }

    @Unique
    private void naraka$blitToMain(RenderTarget renderTarget, ShaderInstance shaderInstance) {
        RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
        mainTarget.bindWrite(false);

        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO,
                GlStateManager.DestFactor.ONE
        );
        RenderSystem.disableDepthTest();
        shaderInstance.setSampler("DiffuseSampler", renderTarget.getColorTextureId());
        shaderInstance.apply();
        naraka$drawFullScreenBuffer();
        shaderInstance.clear();

        RenderSystem.enableDepthTest();
    }

    @Inject(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4fStack;popMatrix()Lorg/joml/Matrix4fStack;"))
    private void clearRyoikiHandMask(Camera camera, float partialTick, Matrix4f projectionMatrix, CallbackInfo ci) {
        if (IrisCompat.isShaderPackInUse())
            return;

        RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
        RenderTarget renderTarget = RenderTargetsAccess.naraka$get().ryoikiMask;
        renderTarget.bindWrite(false);

        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        ShaderInstance shaderInstance = Objects.requireNonNull(NarakaShaders.clearHandMask());
        shaderInstance.setSampler("DiffuseSampler", mainTarget.getDepthTextureId());
        shaderInstance.apply();
        naraka$drawFullScreenBuffer();
        shaderInstance.clear();

        RenderSystem.enableDepthTest();
        mainTarget.bindWrite(false);
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V", shift = At.Shift.AFTER))
    private void executeNarakaRenderTargets(DeltaTracker deltaTracker, CallbackInfo ci) {
        naraka$executeBloomComposite();
        naraka$blitToMain(RenderTargetsAccess.naraka$get().longinus, Objects.requireNonNull(blitShader));
    }

    @Unique
    private void naraka$executeBloomComposite() {
        RenderTarget mainTarget = this.minecraft.getMainRenderTarget();
        NarakaRenderTargets narakaRenderTargets = RenderTargetsAccess.naraka$get();

        mainTarget.bindWrite(false);

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

        ShaderInstance shaderInstance = Objects.requireNonNull(NarakaShaders.bloomComposite());
        shaderInstance.setSampler("MaskSampler", narakaRenderTargets.bloomMask.getColorTextureId());
        shaderInstance.setSampler("BloomSampler", narakaRenderTargets.kawase[0].getColorTextureId());
        shaderInstance.apply();
        naraka$drawFullScreenBuffer();
        shaderInstance.clear();

        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
    }
}
