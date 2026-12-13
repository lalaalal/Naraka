package com.yummy.naraka.util;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Use {@link FloatInterpolation} for float
 */
public interface Interpolation<T> {
    Interpolation<Vec3> VEC3_LINEAR = Mth::lerp;
    Interpolation<Vec3> VEC3_EASE_OUT = VEC3_LINEAR.withEasing(EasingFunction.EASE_OUT);
    Interpolation<Vec3> VEC3_EASE_IN = VEC3_LINEAR.withEasing(EasingFunction.EASE_IN);

    Interpolation<Vector3fc> VECTOR3F_LINEAR = (t, from, to) -> from.lerp(to, t, new Vector3f());
    Interpolation<Vector3fc> VECTOR3F_EASE_OUT = VECTOR3F_LINEAR.withEasing(EasingFunction.EASE_OUT);
    Interpolation<Vector3fc> VECTOR3F_EASE_IN = VECTOR3F_LINEAR.withEasing(EasingFunction.EASE_IN);

    Interpolation<Quaternionfc> Q_LINEAR = (alpha, from, to) -> from.slerp(to, alpha, new Quaternionf());
    Interpolation<Quaternionfc> Q_EASE_OUT = Q_LINEAR.withEasing(EasingFunction.EASE_OUT);
    Interpolation<Quaternionfc> Q_EASE_IN = Q_LINEAR.withEasing(EasingFunction.EASE_IN);

    static <T> T interpolate(float t, T from, T to, EasingFunction easing, Interpolation<T> interpolation) {
        return interpolation.apply(easing.apply(t), from, to);
    }

    static float interpolate(float t, float from, float to, EasingFunction easing) {
        return Mth.lerp(easing.apply(t), from, to);
    }

    T apply(float t, T from, T to);

    default Interpolation<T> withEasing(EasingFunction easingFunction) {
        return (t, from, to) -> interpolate(t, from, to, easingFunction, this);
    }

    interface Float {
        float apply(float t, float from, float to);
    }
}
