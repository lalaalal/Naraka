package com.yummy.naraka.client.util;

import com.yummy.naraka.Platform;
import com.yummy.naraka.mixin.iris.IrisOuterWrappedRenderTypeInvoker;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.renderer.rendertype.RenderType;

public class IrisCompat {
    public static final boolean LOADED = Platform.getInstance().modExists("iris");

    public static boolean isRenderingShadowPass() {
        return LOADED && IrisApi.getInstance().isRenderingShadowPass();
    }

    public static boolean isShaderPackInUse() {
        return LOADED && IrisApi.getInstance().isShaderPackInUse();
    }

    public static RenderType unwrapIrisRenderType(RenderType renderType) {
        if (LOADED && renderType instanceof IrisOuterWrappedRenderTypeInvoker outerWrappedRenderType)
            return outerWrappedRenderType.naraka$unwrap();
        return renderType;
    }
}
