package com.yummy.naraka.util;

@FunctionalInterface
public interface EasingFunction {
    EasingFunction IDENTITY = x -> x;
    EasingFunction EASE_IN = NarakaInterpolationUtils::easeIn;
    EasingFunction EASE_OUT = NarakaInterpolationUtils::easeOut;
    EasingFunction ARCH_OUT = EASE_OUT.pingPong();

    float apply(float x);

    default EasingFunction pingPong() {
        return x -> NarakaInterpolationUtils.pingPong(x, this);
    }

    default EasingFunction reverse() {
        return x -> 1 - this.apply(x);
    }

    default EasingFunction roundTrip(EasingFunction returnEasing) {
        return x -> {
            x = Math.clamp(x, 0.0f, 1.0f);
            if (x < 0.5f) {
                return this.apply(x * 2.0f);
            } else {
                return 1 - returnEasing.apply((x - 0.5f) * 2.0f);
            }
        };
    }
}
