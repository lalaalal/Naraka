package com.yummy.naraka.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.client.init.ShaderRegistry;
import net.minecraft.client.renderer.ShaderInstance;

import javax.annotation.Nullable;

public final class NarakaShaders {
    @Nullable
    private static ShaderInstance longinus;
    @Nullable
    private static ShaderInstance longinusCutout;
    @Nullable
    private static ShaderInstance ryoikiMask;
    @Nullable
    private static ShaderInstance clearHandMask;

    public static ShaderInstance longinus() {
        if (longinus == null)
            throw new IllegalStateException("longinus shader is not initialized");
        return longinus;
    }

    public static ShaderInstance longinusCutout() {
        if (longinusCutout == null)
            throw new IllegalStateException("longinus_cutout shader is not initialized");
        return longinusCutout;
    }

    public static ShaderInstance ryoikiMask() {
        if (ryoikiMask == null)
            throw new IllegalStateException("ryoiki_mask is not initialized");
        return ryoikiMask;
    }

    public static ShaderInstance clearHandMask() {
        if (clearHandMask == null)
            throw new IllegalStateException("clear_hand_mask is not initialized");
        return clearHandMask;
    }

    public static void initialize() {
        ShaderRegistry.register(NarakaMod.location("longinus"), DefaultVertexFormat.POSITION, shaderInstance -> {
            longinus = shaderInstance;
        });
        ShaderRegistry.register(NarakaMod.location("longinus_cutout"), DefaultVertexFormat.POSITION_TEX, shaderInstance -> {
            longinusCutout = shaderInstance;
        });
        ShaderRegistry.register(NarakaMod.location("ryoiki_mask"), DefaultVertexFormat.POSITION_COLOR, shaderInstance -> {
            ryoikiMask = shaderInstance;
        });
        ShaderRegistry.register(NarakaMod.location("clear_hand_mask"), DefaultVertexFormat.POSITION, shaderInstance -> {
            clearHandMask = shaderInstance;
        });
    }
}
