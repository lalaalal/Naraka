package com.yummy.naraka.util.interpolation;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * A composite easing function supports serialization
 */
public class CompositeEasing implements EasingFunction {
    public static final Codec<CompositeEasing> CODEC = Entry.CODEC.listOf()
            .xmap(CompositeEasing::new, compositeEasing -> compositeEasing.entries);
    public static final StreamCodec<RegistryFriendlyByteBuf, CompositeEasing> STREAM_CODEC = Entry.STREAM_CODEC.apply(ByteBufCodecs.list())
            .map(CompositeEasing::new, compositeEasing -> compositeEasing.entries);

    private final List<Entry> entries;

    public static CompositeEasing single(Holder<EasingFunction> easing, boolean reversed) {
        return builder().append(1, easing, reversed).build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static CompositeEasing roundTrip(Holder<EasingFunction> first, Holder<EasingFunction> second) {
        return builder()
                .append(0.5f, first, false)
                .append(1f, second, true)
                .build();
    }

    private CompositeEasing(List<Entry> entries) {
        this.entries = Collections.unmodifiableList(entries);
    }

    @Override
    public float apply(float x) {
        for (Entry entry : entries) {
            if (entry.canApply(x))
                return entry.apply(x);
        }
        return x;
    }

    private record Entry(float start, float end, Either<Holder<EasingFunction>, CompositeEasing> easing,
                         float multiplier, float offset, boolean reversed) implements EasingFunction {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        Codec.FLOAT.fieldOf("start").forGetter(Entry::start),
                        Codec.FLOAT.fieldOf("end").forGetter(Entry::end),
                        Codec.either(EasingFunction.CODEC, CompositeEasing.CODEC).fieldOf("easing").forGetter(Entry::easing),
                        Codec.FLOAT.fieldOf("multiplier").forGetter(Entry::multiplier),
                        Codec.FLOAT.fieldOf("offset").forGetter(Entry::offset),
                        Codec.BOOL.fieldOf("reversed").forGetter(Entry::reversed)
                ).apply(instance, Entry::new)
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT,
                Entry::start,
                ByteBufCodecs.FLOAT,
                Entry::end,
                ByteBufCodecs.either(EasingFunction.STREAM_CODEC, CompositeEasing.STREAM_CODEC),
                Entry::easing,
                ByteBufCodecs.FLOAT,
                Entry::multiplier,
                ByteBufCodecs.FLOAT,
                Entry::offset,
                ByteBufCodecs.BOOL,
                Entry::reversed,
                Entry::new
        );

        public Entry(float start, float end, Holder<EasingFunction> easing, float multiplier, float offset, boolean reversed) {
            this(start, end, Either.left(easing), multiplier, offset, reversed);
        }

        public Entry(float start, float end, CompositeEasing easing, float multiplier, float offset, boolean reversed) {
            this(start, end, Either.right(easing), multiplier, offset, reversed);
        }

        private EasingFunction pickEasingFunction() {
            Optional<CompositeEasing> left = easing.right();
            if (left.isPresent())
                return left.get();
            return easing.orThrow().value();
        }

        public boolean canApply(float x) {
            return start() <= x && x <= end();
        }

        private float fitInput(float x) {
            float duration = end() - start();
            return (x - start()) / duration;
        }

        @Override
        public float apply(float x) {
            x = fitInput(x);
            float result = pickEasingFunction().apply(x) * multiplier + offset;
            if (reversed)
                return 1 - result;
            return result;
        }
    }

    public static class Builder {
        private final List<Entry> entries = new ArrayList<>();
        private float currentStart = 0f;

        public Builder append(float end, Holder<EasingFunction> easing, float multiplier, float offset, boolean reversed) {
            if (end < 0 || 1 < end)
                throw new IllegalStateException("end must be in range [0, 1]");
            if (end <= currentStart)
                throw new IllegalStateException("Current start time (%f) is later than given end time (%f)".formatted(currentStart, end));

            entries.add(new Entry(currentStart, end, easing, multiplier, offset, reversed));
            currentStart = end;
            return this;
        }

        public Builder append(float end, Holder<EasingFunction> easing, boolean reversed) {
            return append(end, easing, 1, 0, reversed);
        }

        public Builder append(float end, CompositeEasing easing, float multiplier, float offset, boolean reversed) {
            if (end < 0 || 1 < end)
                throw new IllegalStateException("end must be in range [0, 1]");
            if (end <= currentStart)
                throw new IllegalStateException("Current start time (%f) is later than given end time (%f)".formatted(currentStart, end));

            entries.add(new Entry(currentStart, end, easing, multiplier, offset, reversed));
            currentStart = end;
            return this;
        }

        public Builder append(float end, CompositeEasing easing, boolean reversed) {
            return append(end, easing, 1, 0, reversed);
        }

        public CompositeEasing build() {
            if (currentStart != 1.0f)
                throw new IllegalStateException("Easing is not completed");
            return new CompositeEasing(entries);
        }
    }
}
