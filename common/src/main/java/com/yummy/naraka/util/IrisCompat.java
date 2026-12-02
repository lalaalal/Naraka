package com.yummy.naraka.util;

import com.yummy.naraka.Platform;
import net.irisshaders.iris.api.v0.IrisApi;

public class IrisCompat {
    private static final boolean IRIS_LOADED = Platform.getInstance().modExists("iris");

    public static boolean isRenderingShadowPass() {
        return IRIS_LOADED && IrisApi.getInstance().isRenderingShadowPass();
    }
}
