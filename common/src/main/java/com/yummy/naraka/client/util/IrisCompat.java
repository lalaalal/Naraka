package com.yummy.naraka.client.util;

import com.yummy.naraka.Platform;

public class IrisCompat {
    public static final boolean LOADED = Platform.getInstance().modExists("iris");

    public static boolean renderingHand = false;

    public static boolean isRenderingShadowPass() {
        return LOADED;
    }

    public static boolean isShaderPackInUse() {
        return LOADED;
    }

    public static boolean isRenderingHand() {
        return LOADED && renderingHand;
    }
}
