package com.yummy.naraka.client.renderer.uniform;

import com.mojang.blaze3d.shaders.AbstractUniform;
import com.mojang.blaze3d.shaders.Shader;
import com.mojang.blaze3d.shaders.Uniform;
import net.minecraft.client.renderer.EffectInstance;
import org.joml.Vector2f;
import org.joml.Vector2fc;

import java.util.function.BiConsumer;

public class UniformBuffer<T> {
    private final Type<T> type;
    private final String name;
    private T value;

    public static UniformBuffer<Integer> createInteger(String name) {
        return new UniformBuffer<>(Type.INT, name);
    }

    public static UniformBuffer<Float> createFloat(String name) {
        return new UniformBuffer<>(Type.FLOAT, name);
    }

    public static UniformBuffer<Vector2fc> createVector2f(String name) {
        return new UniformBuffer<>(Type.VECTOR2F, name);
    }

    private UniformBuffer(Type<T> type, String name) {
        this.type = type;
        this.name = name;
        this.value = type.defaultValue();
    }

    public Uniform createUniform(Shader parent) {
        return type.createUniform(name, parent);
    }

    public void storeValue(T value) {
        this.value = value;
    }

    public void setUniform(EffectInstance effectInstance) {
        AbstractUniform uniform = effectInstance.safeGetUniform(name);
        type.set(uniform, value);
    }

    private interface Type<T> {
        Type<Integer> INT = create(Uniform.UT_INT1, 1, 0, AbstractUniform::set);
        Type<Float> FLOAT = create(Uniform.UT_FLOAT1, 1, 0f, AbstractUniform::set);
        Type<Vector2fc> VECTOR2F = create(Uniform.UT_FLOAT2, 2, new Vector2f(0, 0), (uniform, value) -> uniform.set(value.x(), value.y()));

        static <T> Type<T> create(final int id, final int count, final T defaultValue, final BiConsumer<AbstractUniform, T> setter) {
            return new Type<>() {
                @Override
                public Uniform createUniform(String name, Shader parent) {
                    return new Uniform(name, id, count, parent);
                }

                @Override
                public T defaultValue() {
                    return defaultValue;
                }

                @Override
                public void set(AbstractUniform uniform, T value) {
                    setter.accept(uniform, value);
                }
            };
        }

        Uniform createUniform(String name, Shader parent);

        void set(AbstractUniform uniform, T value);

        T defaultValue();
    }
}
