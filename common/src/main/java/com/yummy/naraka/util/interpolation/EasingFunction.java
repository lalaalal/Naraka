package com.yummy.naraka.util.interpolation;

import com.mojang.serialization.Codec;
import com.yummy.naraka.core.registries.NarakaRegistries;
import net.minecraft.core.Holder;

@FunctionalInterface
public interface EasingFunction {
    Codec<Holder<EasingFunction>> CODEC = NarakaRegistries.EASING_FUNCTION.holderCodec();

    EasingFunction LINEAR = x -> x;
    EasingFunction CONSTANT = x -> 1;
    EasingFunction EASE_IN = NarakaInterpolationUtils::easeIn;
    EasingFunction EASE_OUT = NarakaInterpolationUtils::easeOut;
    EasingFunction EASE_IN_OUT = NarakaInterpolationUtils::easeInOut;
    EasingFunction ARCH_OUT = EASE_OUT.pingPong();

    float apply(float x);

    default EasingFunction pingPong() {
        return x -> NarakaInterpolationUtils.pingPong(x, this);
    }

    default EasingFunction reverse() {
        return x -> 1 - this.apply(x);
    }

    default EasingFunction roundTrip(EasingFunction returnEasing) {
        return x -> NarakaInterpolationUtils.roundTrip(x, this, returnEasing);
    }
}
