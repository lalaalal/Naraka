package com.yummy.naraka.mixin.iris;

import net.irisshaders.iris.layer.OuterWrappedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(OuterWrappedRenderType.class)
public interface IrisOuterWrappedRenderTypeInvoker {
    @Invoker("unwrap")
    RenderType naraka$unwrap();
}
