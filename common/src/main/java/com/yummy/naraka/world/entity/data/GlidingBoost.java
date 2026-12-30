package com.yummy.naraka.world.entity.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yummy.naraka.client.renderer.uniform.UniformLayoutRegistry;
import com.yummy.naraka.core.posteffects.RadialBlurConfig;
import com.yummy.naraka.util.NarakaEntityUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;

public record GlidingBoost(float value, float delta, boolean wasSprinting) {
    public static final Codec<GlidingBoost> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.FLOAT.fieldOf("value").forGetter(GlidingBoost::value),
                    Codec.FLOAT.fieldOf("delta").forGetter(GlidingBoost::delta),
                    Codec.BOOL.fieldOf("was_sprinting").forGetter(GlidingBoost::wasSprinting)
            ).apply(instance, GlidingBoost::new)
    );
    public static final StreamCodec<ByteBuf, GlidingBoost> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT,
            GlidingBoost::value,
            ByteBufCodecs.FLOAT,
            GlidingBoost::delta,
            ByteBufCodecs.BOOL,
            GlidingBoost::wasSprinting,
            GlidingBoost::new
    );

    public static final float MIN_BOOST = 0f;
    public static final float MAX_BOOST = 1f;
    public static final float DEFAULT_INTERVAL = 1f / RadialBlurConfig.DEFAULT_DURATION;

    public static final GlidingBoost ZERO = of(0f);

    public static GlidingBoost of(float value) {
        return new GlidingBoost(value, 0f, false);
    }

    public static GlidingBoost get(LivingEntity livingEntity) {
        if (!EntityDataHelper.hasEntityData(livingEntity, NarakaEntityDataTypes.GLIDING_BOOST.get()))
            EntityDataHelper.setEntityData(livingEntity, NarakaEntityDataTypes.GLIDING_BOOST.get(), ZERO);
        return EntityDataHelper.getRawEntityData(livingEntity, NarakaEntityDataTypes.GLIDING_BOOST.get());
    }

    public GlidingBoost update(LivingEntity livingEntity) {
        if (!livingEntity.level().isClientSide())
            return this;
        if (NarakaEntityUtils.canBoostGlide(livingEntity))
            return increase(livingEntity);
        return decrease(livingEntity);
    }

    private GlidingBoost increase(LivingEntity livingEntity) {
        float increased = Math.min(MAX_BOOST, value + DEFAULT_INTERVAL);
        if (value == 0) {
            UniformLayoutRegistry.getInstance().prepare(livingEntity.tickCount, RadialBlurConfig.START_FROM_ZERO);
        } else if (this.decreased()) {
            UniformLayoutRegistry.getInstance().prepare(livingEntity.tickCount, RadialBlurConfig.START_NORMAL);
        }
        boolean isSprinting = updateSprint(livingEntity);
        return new GlidingBoost(increased, increased - value, isSprinting);
    }

    private GlidingBoost decrease(LivingEntity livingEntity) {
        float decreased = Math.max(MIN_BOOST, value - DEFAULT_INTERVAL);
        if (this.increased() || this.value == MAX_BOOST)
            UniformLayoutRegistry.getInstance().prepare(livingEntity.tickCount, RadialBlurConfig.stop(decreased * RadialBlurConfig.DEFAULT_DURATION));
        return new GlidingBoost(decreased, decreased - value, false);
    }

    private boolean updateSprint(LivingEntity livingEntity) {
        if (!wasSprinting && livingEntity.isSprinting()) {
            UniformLayoutRegistry.getInstance().prepare(livingEntity.tickCount, RadialBlurConfig.START_SPRINT);
            return true;
        }
        return false;
    }

    public boolean increased() {
        return delta > 0;
    }

    public boolean decreased() {
        return delta < 0;
    }

    public boolean shouldUseRadialBlurEffect() {
        return value > 0;
    }
}
