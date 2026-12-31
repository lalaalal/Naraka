package com.yummy.naraka.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yummy.naraka.client.NarakaRenderTypes;
import com.yummy.naraka.client.renderer.entity.state.HerobrineScarfRenderState;
import com.yummy.naraka.client.renderer.entity.state.ScarfMesh;
import com.yummy.naraka.client.renderer.entity.state.WavingScarfRenderState;
import com.yummy.naraka.client.renderer.entity.state.WavingScarfTexture;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<S extends HumanoidRenderState> {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("RETURN"))
    public void submitHerobrineScarf(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot, CallbackInfo ci) {
        if (!NarakaConfig.CLIENT.useVanillaCape.getValue()
                && state instanceof HerobrineScarfRenderState herobrineScarfRenderState) {
            WavingScarfRenderState wavingScarfRenderState = herobrineScarfRenderState.naraka$getScarfRenderState();
            if (!wavingScarfRenderState.display)
                return;
            for (ScarfMesh scarfMesh : wavingScarfRenderState.scarfMeshList) {
                scarfMesh.submit(
                        poseStack, submitNodeCollector,
                        this::naraka$getOutsideRenderType,
                        this::naraka$getInsideRenderType,
                        lightCoords, -1
                );
            }
        }
    }

    @Unique
    private RenderType naraka$getOutsideRenderType(WavingScarfTexture textureInfo) {
        return RenderTypes.entityCutoutCull(textureInfo.texture(false));
    }

    @Unique
    private RenderType naraka$getInsideRenderType(WavingScarfTexture textureInfo) {
        return NarakaRenderTypes.longinusCutout(textureInfo.texture(false));
    }
}
