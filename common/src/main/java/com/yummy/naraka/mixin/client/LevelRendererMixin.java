package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.client.NarakaShaders;
import com.yummy.naraka.client.NarakaTextures;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.init.DimensionSkyRendererRegistry;
import com.yummy.naraka.client.renderer.NarakaRenderBuffers;
import com.yummy.naraka.client.renderer.NarakaRenderTargets;
import com.yummy.naraka.client.renderer.NarakaSkyRenderer;
import com.yummy.naraka.client.renderer.RenderTargetsAccess;
import com.yummy.naraka.client.util.NarakaRenderUtils;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.Objects;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements RenderTargetsAccess {
    @Shadow
    @Nullable
    private ClientLevel level;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private final NarakaRenderTargets naraka$renderTargets = new NarakaRenderTargets(Minecraft.getInstance());

    @Inject(method = "<init>", at = @At("RETURN"))
    private void prepareDimensionSkyRenderers(Minecraft minecraft, EntityRenderDispatcher entityRenderDispatcher, BlockEntityRenderDispatcher blockEntityRenderDispatcher, RenderBuffers renderBuffers, CallbackInfo ci) {
        DimensionSkyRendererRegistry.setup();
    }

    @Override
    public NarakaRenderTargets naraka$getRenderTargets() {
        return naraka$renderTargets;
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getModelViewStack()Lorg/joml/Matrix4fStack;"))
    private void clearAndCopyDepth(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        naraka$renderTargets.clear();
    }

    @Unique
    private void naraka$copyDepth(RenderTarget sourceTarget, RenderTarget destinationTarget) {
        destinationTarget.bindWrite(true);

        RenderSystem.colorMask(false, false, false, false);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.depthFunc(GL11.GL_ALWAYS);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();

        ShaderInstance shaderInstance = Objects.requireNonNull(NarakaShaders.copyDepth());
        shaderInstance.setSampler("DepthSampler", sourceTarget.getDepthTextureId());
        shaderInstance.apply();
        NarakaRenderUtils.drawFullScreenBuffer();
        shaderInstance.clear();

        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.enableCull();
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getCloudsType()Lnet/minecraft/client/CloudStatus;"))
    private void endBatches(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        RenderTarget mainTarget = minecraft.getMainRenderTarget();
        naraka$copyDepth(mainTarget, naraka$renderTargets.ryoikiMask);
        NarakaRenderBuffers.naraka$get()
                .naraka$endBatches(RenderTypeGroup.RYOIKI_MASK);

        naraka$copyDepth(mainTarget, naraka$renderTargets.longinus);
        NarakaRenderBuffers.naraka$get()
                .naraka$endBatches(RenderTypeGroup.LONGINUS);

        naraka$copyDepth(mainTarget, naraka$renderTargets.bloomMask);
        NarakaRenderBuffers.naraka$get()
                .naraka$endBatches(RenderTypeGroup.BLOOM_MASK);
        naraka$executeKawase();
    }

    @Unique
    private void naraka$executeKawase() {
        naraka$drawKawase(naraka$renderTargets.bloomMask, naraka$renderTargets.kawase[1], NarakaShaders.kawaseDown());
        for (int index = 1; index < naraka$renderTargets.kawase.length - 1; index++)
            naraka$drawKawase(naraka$renderTargets.kawase[index], naraka$renderTargets.kawase[index + 1], NarakaShaders.kawaseDown());
        for (int index = naraka$renderTargets.kawase.length - 1; index > 0; index--)
            naraka$drawKawase(naraka$renderTargets.kawase[index], naraka$renderTargets.kawase[index - 1], NarakaShaders.kawaseUp());
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    @Unique
    private void naraka$drawKawase(RenderTarget input, RenderTarget output, ShaderInstance shaderInstance) {
        output.bindWrite(true);
        output.setFilterMode(GL11.GL_LINEAR);
        input.setFilterMode(GL11.GL_LINEAR);

        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        shaderInstance.setSampler("InSampler", input.getColorTextureId());
        shaderInstance.apply();
        BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        bufferBuilder.addVertex(0.0F, 0.0F, 0.0F);
        bufferBuilder.addVertex(1.0F, 0.0F, 0.0F);
        bufferBuilder.addVertex(1.0F, 1.0F, 0.0F);
        bufferBuilder.addVertex(0.0F, 1.0F, 0.0F);
        BufferUploader.draw(bufferBuilder.buildOrThrow());
        shaderInstance.clear();

        RenderSystem.enableDepthTest();
    }

    @ModifyVariable(method = "renderClouds", at = @At(value = "STORE"), ordinal = 4)
    private static double speedUpClouds(double original) {
        if (naraka$isHerobrineSkyEnabled())
            return original * NarakaConfig.CLIENT.herobrineSkyCloudSpeed.getValue();
        return original;
    }

    @ModifyExpressionValue(method = "renderClouds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getCloudColor(F)Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 modifyCloudColor(Vec3 original) {
        if (naraka$isHerobrineSkyEnabled())
            return new Vec3(1, 1, 1);
        return original;
    }

    @WrapOperation(
            method = "renderSky",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"),
            slice = @Slice(
                    from = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/LevelRenderer;MOON_LOCATION:Lnet/minecraft/resources/ResourceLocation;", opcode = Opcodes.GETSTATIC),
                    to = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;defaultBlendFunc()V")
            )
    )
    private static void skipVanillaMoon(MeshData meshData, Operation<Void> original) {
        if (naraka$isHerobrineSkyEnabled()) {
            meshData.close();
        } else {
            original.call(meshData);
        }
    }

    @ModifyExpressionValue(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getStarBrightness(F)F"))
    private static float modifyStarBrightness(float original) {
        if (naraka$isHerobrineSkyEnabled())
            return 0;
        return original;
    }

    @Inject(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getStarBrightness(F)F"))
    private void renderEclipse(Matrix4f frustumMatrix, Matrix4f projectionMatrix, float partialTick, Camera camera, boolean isFoggy, Runnable skyFogSetup, CallbackInfo ci, @Local Tesselator tesselator, @Local PoseStack poseStack) {
        if (naraka$isHerobrineSkyEnabled()) {
            NarakaSkyRenderer.renderEclipse(poseStack, tesselator, NarakaTextures.ECLIPSE);
        }
    }

    @Inject(method = "renderSky", at = @At("RETURN"))
    private void renderDimensionSky(Matrix4f frustumMatrix, Matrix4f projectionMatrix, float partialTick, Camera camera, boolean isFoggy, Runnable skyFogSetup, CallbackInfo ci) {
        if (level == null)
            return;
        DimensionSkyRendererRegistry.get(level.dimension())
                .renderSky(level, frustumMatrix, projectionMatrix, partialTick, camera, isFoggy, skyFogSetup);
    }

    @Inject(method = "resize", at = @At("RETURN"))
    private void onResize(int width, int height, CallbackInfo ci) {
        naraka$renderTargets.resize(width, height);
    }

    @Inject(method = "close", at = @At("RETURN"))
    private void onClose(CallbackInfo ci) {
        naraka$renderTargets.destroyBuffers();
    }

    @Unique
    private static boolean naraka$isHerobrineSkyEnabled() {
        return NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue();
    }
}
