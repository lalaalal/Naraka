package com.yummy.naraka.util.interpolation;

import com.yummy.naraka.core.registries.HolderProxy;
import com.yummy.naraka.core.registries.NarakaRegistries;
import com.yummy.naraka.core.registries.RegistryProxy;
import net.minecraft.core.Holder;

public class NarakaEasingFunctions {
    public static final Holder<EasingFunction> LINEAR = register("linear", EasingFunction.IDENTITY);
    public static final Holder<EasingFunction> CONSTANT = register("constant", EasingFunction.CONSTANT);
    public static final Holder<EasingFunction> EASE_IN = register("ease_in", EasingFunction.EASE_IN);
    public static final Holder<EasingFunction> EASE_OUT = register("ease_out", EasingFunction.EASE_OUT);
    public static final Holder<EasingFunction> EASE_IN_OUT = register("ease_in_out", EasingFunction.EASE_IN_OUT);

    public static void initialize() {

    }

    private static HolderProxy<EasingFunction, EasingFunction> register(String name, EasingFunction easingFunction) {
        return RegistryProxy.register(NarakaRegistries.Keys.EASING_FUNCTION, name, () -> easingFunction);
    }
}
