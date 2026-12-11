package com.yummy.naraka.mixin.client;

import com.yummy.naraka.client.NarakaClientContext;
import com.yummy.naraka.config.NarakaConfig;
import net.minecraft.client.renderer.CloudRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {
    @ModifyVariable(
            method = "prepare(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/phys/Vec3;x:D", opcode = Opcodes.GETFIELD),
            name = "cloudOffset"
    )
    private float speedUpClouds(float cloudOffset) {
        if (NarakaClientContext.ENABLE_HEROBRINE_SKY.getValue())
            return cloudOffset * NarakaConfig.CLIENT.herobrineSkyCloudSpeed.getValue();
        return cloudOffset;
    }
}
