package com.yummy.naraka.client.util;

import com.yummy.naraka.Platform;
import net.irisshaders.iris.api.v0.IrisApi;

public class IrisCompat {
    public static final boolean LOADED = Platform.getInstance().modExists("iris");

    public static boolean renderingHand = false;

    public static boolean isRenderingShadowPass() {
        return LOADED && IrisApi.getInstance().isRenderingShadowPass();
    }

    public static boolean isShaderPackInUse() {
        return LOADED && IrisApi.getInstance().isShaderPackInUse();
    }

    public static boolean isRenderingHand() {
        return LOADED && renderingHand;
    }
}
