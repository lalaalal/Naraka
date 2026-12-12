package com.yummy.naraka.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.joml.Vector2f;
import org.joml.Vector2fc;

public class NarakaStreamCodecs {
    public static final StreamCodec<ByteBuf, Vector2fc> VECTOR2F = StreamCodec.of(
            (output, value) -> {
                output.writeFloat(value.x());
                output.writeFloat(value.y());
            },
            buffer -> new Vector2f(buffer.readFloat(), buffer.readFloat())
    );
}
