package com.yummy.naraka.world.entity.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public class DynamicPostEffect {
    public static final Codec<DynamicPostEffect> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Identifier.CODEC.fieldOf("id").forGetter(DynamicPostEffect::id),
                    Codec.INT.fieldOf("remaining_tick").forGetter(effect -> effect.remainingTick)
            ).apply(instance, DynamicPostEffect::new)
    );
    public static final StreamCodec<ByteBuf, DynamicPostEffect> STREAM_CODEC = Identifier.STREAM_CODEC
            .map(DynamicPostEffect::new, DynamicPostEffect::id);

    private final Identifier id;
    private int remainingTick;

    public DynamicPostEffect(Identifier id) {
        this.id = id;
        this.remainingTick = 1;
    }

    public DynamicPostEffect(Identifier id, int duration) {
        this.id = id;
        this.remainingTick = Math.max(duration, 0);
    }

    public Identifier id() {
        return id;
    }

    /**
     * @return true if this effect should be preserved
     */
    public boolean tick() {
        remainingTick -= 1;

        return remainingTick > 0;
    }

    public void updateRemainingTick(int duration) {
        this.remainingTick = Math.max(duration, 0);
    }
}
