package com.yummy.naraka.util.interpolation;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@FunctionalInterface
public interface Interpolation<T> {
    Float FLOAT_LINEAR = Mth::lerp;
    Float FLOAT_EASE_OUT = FLOAT_LINEAR.withEasing(EasingFunction.EASE_OUT);
    Float FLOAT_EASE_IN = FLOAT_LINEAR.withEasing(EasingFunction.EASE_IN);

    Interpolation<Vec3> VEC3_LINEAR = NarakaInterpolationUtils::lerp;
    Interpolation<Vec3> VEC3_EASE_OUT = VEC3_LINEAR.withEasing(EasingFunction.EASE_OUT);
    Interpolation<Vec3> VEC3_EASE_IN = VEC3_LINEAR.withEasing(EasingFunction.EASE_IN);

    Interpolation<Vector3fc> VECTOR3F_LINEAR = (t, from, to) -> from.lerp(to, t, new Vector3f());
    Interpolation<Vector3fc> VECTOR3F_EASE_OUT = VECTOR3F_LINEAR.withEasing(EasingFunction.EASE_OUT);
    Interpolation<Vector3fc> VECTOR3F_EASE_IN = VECTOR3F_LINEAR.withEasing(EasingFunction.EASE_IN);

    Interpolation<Quaternionfc> Q_LINEAR = (alpha, from, to) -> from.slerp(to, alpha, new Quaternionf());
    Interpolation<Quaternionfc> Q_EASE_OUT = Q_LINEAR.withEasing(EasingFunction.EASE_OUT);
    Interpolation<Quaternionfc> Q_EASE_IN = Q_LINEAR.withEasing(EasingFunction.EASE_IN);

    static <T> T interpolate(float t, T from, T to, EasingFunction easing, Interpolation<T> interpolation) {
        t = Math.clamp(t, 0, 1);
        return interpolation.apply(easing.apply(t), from, to);
    }

    static float interpolate(float t, float from, float to, EasingFunction easing) {
        t = Math.clamp(t, 0, 1);
        return Mth.lerp(easing.apply(t), from, to);
    }

    T apply(float t, T from, T to);

    default Interpolation<T> withEasing(EasingFunction easing) {
        return (t, from, to) -> interpolate(t, from, to, easing, this);
    }

    @FunctionalInterface
    interface Float {
        static float interpolate(float t, float from, float to, EasingFunction easing, Float interpolation) {
            return interpolation.apply(easing.apply(t), from, to);
        }

        float apply(float t, float from, float to);

        default Float withEasing(EasingFunction easing) {
            return (t, from, to) -> interpolate(t, from, to, easing, this);
        }
    }
}
