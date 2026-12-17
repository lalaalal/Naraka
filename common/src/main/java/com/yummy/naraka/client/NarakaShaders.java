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
    @Nullable
    private static ShaderInstance bloomMask;
    @Nullable
    private static ShaderInstance kawaseDown;
    @Nullable
    private static ShaderInstance kawaseUp;
    @Nullable
    private static ShaderInstance bloomComposite;
    @Nullable
    private static ShaderInstance copyDepth;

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

    public static ShaderInstance bloomMask() {
        if (bloomMask == null)
            throw new IllegalStateException("bloom_mask is not initialized");
        return bloomMask;
    }

    public static ShaderInstance kawaseDown() {
        if (kawaseDown == null)
            throw new IllegalStateException("kawase_down is not initialized");
        return kawaseDown;
    }

    public static ShaderInstance kawaseUp() {
        if (kawaseUp == null)
            throw new IllegalStateException("kawase_up is not initialized");
        return kawaseUp;
    }

    public static ShaderInstance bloomComposite() {
        if (bloomComposite == null)
            throw new IllegalStateException("bloom_composite is not initialized");
        return bloomComposite;
    }

    public static ShaderInstance copyDepth() {
        if (copyDepth == null)
            throw new IllegalStateException("copy_depth is not initialized");
        return copyDepth;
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
        ShaderRegistry.register(NarakaMod.location("clear_hand_mask"), DefaultVertexFormat.BLIT_SCREEN, shaderInstance -> {
            clearHandMask = shaderInstance;
        });
        ShaderRegistry.register(NarakaMod.location("bloom_mask"), DefaultVertexFormat.POSITION_COLOR, shaderInstance -> {
            bloomMask = shaderInstance;
        });
        ShaderRegistry.register(NarakaMod.location("kawase_down"), DefaultVertexFormat.BLIT_SCREEN, shaderInstance -> {
            kawaseDown = shaderInstance;
        });
        ShaderRegistry.register(NarakaMod.location("kawase_up"), DefaultVertexFormat.BLIT_SCREEN, shaderInstance -> {
            kawaseUp = shaderInstance;
        });
        ShaderRegistry.register(NarakaMod.location("bloom_composite"), DefaultVertexFormat.BLIT_SCREEN, shaderInstance -> {
            bloomComposite = shaderInstance;
        });
        ShaderRegistry.register(NarakaMod.location("copy_depth"), DefaultVertexFormat.BLIT_SCREEN, shaderInstance -> {
            copyDepth = shaderInstance;
        });
    }
}
