package com.yummy.naraka.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.Util;
import net.minecraft.core.IdMapper;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;
import org.joml.Vector2fc;

public class NarakaStreamCodecs {
    private static final IdMapper<SoundSource> SOUND_SOURCE_ID_MAPPER = Util.make(() -> {
        IdMapper<SoundSource> idMapper = new IdMapper<>();
        for (SoundSource value : SoundSource.values())
            idMapper.add(value);
        return idMapper;
    });

    public static final StreamCodec<ByteBuf, Vec3> VEC3 = StreamCodec.of(
            (output, value) -> {
                output.writeDouble(value.x);
                output.writeDouble(value.y);
                output.writeDouble(value.z);
            },
            buffer -> new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble())
    );

    public static final StreamCodec<ByteBuf, Vector2fc> VECTOR2F = StreamCodec.of(
            (output, value) -> {
                output.writeFloat(value.x());
                output.writeFloat(value.y());
            },
            buffer -> new Vector2f(buffer.readFloat(), buffer.readFloat())
    );

    public static final StreamCodec<ByteBuf, SoundSource> SOUND_SOURCE = ByteBufCodecs.idMapper(
            SOUND_SOURCE_ID_MAPPER::byIdOrThrow, SOUND_SOURCE_ID_MAPPER::getIdOrThrow
    );
}
