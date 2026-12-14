package com.yummy.naraka.client.animation;

import com.yummy.naraka.util.interpolation.Interpolation;
import net.minecraft.client.animation.AnimationChannel;
import org.joml.Vector3fc;

public class NarakaInterpolations {
    public static final AnimationChannel.Interpolation EASE_OUT = (vector3f, t, keyframes, start, end, scale) -> {
        Vector3fc vectorStart = keyframes[start].postTarget();
        Vector3fc vectorEnd = keyframes[end].postTarget();
        return vector3f.set(Interpolation.VECTOR3F_EASE_OUT.apply(t, vectorStart, vectorEnd)).mul(scale);
    };

    public static final AnimationChannel.Interpolation EASE_IN = (vector3f, t, keyframes, start, end, scale) -> {
        Vector3fc vectorStart = keyframes[start].postTarget();
        Vector3fc vectorEnd = keyframes[end].postTarget();
        return vector3f.set(Interpolation.VECTOR3F_EASE_IN.apply(t, vectorStart, vectorEnd)).mul(scale);
    };
}
