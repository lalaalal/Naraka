package com.yummy.naraka.util.interpolation;

import com.yummy.naraka.core.registries.HolderProxy;
import com.yummy.naraka.core.registries.NarakaRegistries;
import com.yummy.naraka.core.registries.RegistryWriter;
import net.minecraft.core.Holder;

import java.util.function.Supplier;

public class NarakaEasingFunctions {
    public static final Holder<EasingFunction> LINEAR = register("linear", () -> EasingFunction.LINEAR);
    public static final Holder<EasingFunction> CONSTANT = register("constant", () -> EasingFunction.CONSTANT);
    public static final Holder<EasingFunction> EASE_IN = register("ease_in", () -> EasingFunction.EASE_IN);
    public static final Holder<EasingFunction> EASE_OUT = register("ease_out", () -> EasingFunction.EASE_OUT);
    public static final Holder<EasingFunction> EASE_IN_OUT = register("ease_in_out", () -> EasingFunction.EASE_IN_OUT);

    public static void initialize() {

    }

    private static HolderProxy<EasingFunction, EasingFunction> register(String name, Supplier<EasingFunction> easingFunction) {
        return RegistryWriter.register(NarakaRegistries.Keys.EASING_FUNCTION, name, easingFunction);
    }
}
