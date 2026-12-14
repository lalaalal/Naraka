package com.yummy.naraka.util.interpolation;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class NarakaInterpolationUtils {
    private static final float K = 9.908327f;

    public static float easeOut(float x) {
        x = Math.clamp(x, 0, 1);
        return (K + 1.0f) * x / (K * x + 1.0f);
    }

    public static float easeIn(float x) {
        x = Math.clamp(x, 0, 1);
        return x / (1.0f + K * (1.0f - x));
    }

    public static float easeInOut(float x) {
        if (x < 0.5f) {
            return 0.5f * easeIn(x * 2.0f);
        } else {
            return 0.5f + 0.5f * easeOut((x - 0.5f) * 2.0f);
        }
    }

    public static float pingPong(float x, EasingFunction easing) {
        x = Math.clamp(x, 0, 1);
        float triangle = x < 0.5f ? x * 2.0f : (1.0f - x) * 2.0f;
        return easing.apply(triangle);
    }

    public static float roundTrip(float x, EasingFunction first, EasingFunction second) {
        x = Math.clamp(x, 0.0f, 1.0f);
        if (x < 0.5f) {
            return first.apply(x * 2.0f);
        } else {
            return 1 - second.apply((x - 0.5f) * 2.0f);
        }
    }

    public static float quadraticBezier(float alpha, float v1, float v2, float v3) {
        float m1 = Mth.lerp(alpha, v1, v2);
        float m2 = Mth.lerp(alpha, v2, v3);
        return Mth.lerp(alpha, m1, m2);
    }

    public static Vec3 quadraticBezier(float alpha, Vec3 v1, Vec3 v2, Vec3 v3) {
        Vec3 m1 = v1.lerp(v2, alpha);
        Vec3 m2 = v2.lerp(v3, alpha);
        return m1.lerp(m2, alpha);
    }

    public static Vec3 lerp(float delta, Vec3 start, Vec3 end) {
        return new Vec3(
                Mth.lerp(delta, start.x, end.x),
                Mth.lerp(delta, start.y, end.y),
                Mth.lerp(delta, start.z, end.z)
        );
    }
}
