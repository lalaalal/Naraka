package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.client.init.DimensionSkyRendererRegistry;
import com.yummy.naraka.client.renderer.DimensionTypeProvider;
import com.yummy.naraka.client.renderer.NarakaSkyRenderer;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @Unique
    private static final Vector3fc HEROBRINE_SKY_COLOR = new Vector3f(0.04f, 0.04f, 0.04f);

    @Shadow
    public abstract void renderSkyDisc(RenderPass renderPass, Vector3fc skyColor);

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void checkHerobrineSky(SkyRenderState state, RenderPass renderPass, Vector4f fogColor, CallbackInfo ci) {
        if (NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue()) {
            renderPass.pushDebugGroup(() -> "Sky");
            PoseStack poseStack = new PoseStack();
            this.renderSkyDisc(renderPass, HEROBRINE_SKY_COLOR);
            poseStack.pushPose();
            poseStack.rotate(Axis.YP.rotationDegrees(-90.0F));
            NarakaSkyRenderer.getInstance().renderEclipse(renderPass, poseStack);
            poseStack.popPose();
            renderPass.popDebugGroup();

            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    public void renderDimensionSky(SkyRenderState state, RenderPass renderPass, Vector4f fogColor, CallbackInfo ci) {
        DimensionSkyRendererRegistry.get(DimensionTypeProvider.naraka$get(state).naraka$getDimensionType())
                .renderSky((SkyRenderer) (Object) this, state, renderPass, fogColor);
    }
}
