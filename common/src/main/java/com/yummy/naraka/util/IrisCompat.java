package com.yummy.naraka.util;

import com.yummy.naraka.Platform;
import net.irisshaders.iris.api.v0.IrisApi;

public class IrisCompat {
    public static final boolean IRIS_LOADED = Platform.getInstance().modExists("iris");

    public static boolean renderingHand = false;

    public static boolean isRenderingShadowPass() {
        return IRIS_LOADED && IrisApi.getInstance().isRenderingShadowPass();
    }

    public static boolean isShaderPackInUse() {
        return IRIS_LOADED && IrisApi.getInstance().isShaderPackInUse();
    }

    public static boolean isRenderingHand() {
        return IRIS_LOADED && renderingHand;
    }
}
