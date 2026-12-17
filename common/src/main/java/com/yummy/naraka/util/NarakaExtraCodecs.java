package com.yummy.naraka.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.*;
import com.yummy.naraka.core.registries.RegistryReader;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EquipmentSlot;
import org.joml.Vector2f;
import org.joml.Vector2fc;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public class NarakaExtraCodecs {
    public static final Gson GSON = new GsonBuilder()
            .registerTypeHierarchyAdapter(Style.class, new Style.Serializer())
            .create();

    public static final Codec<SoundSource> SOUND_SOURCE = ExtraCodecs.stringResolverCodec(SoundSource::getName, Util.memoize(NarakaExtraCodecs::getSoundSourceByName));
    public static final Codec<EquipmentSlot> EQUIPMENT_SLOT = ExtraCodecs.stringResolverCodec(EquipmentSlot::getName, EquipmentSlot::byName);
    public static final Codec<Vector2fc> VECTOR2F = Codec.FLOAT
            .listOf()
            .comapFlatMap(
                    list -> Util.fixedSize(list, 2).map(listx -> new Vector2f(listx.get(0), listx.get(1))),
                    vector2f -> List.of(vector2f.x(), vector2f.y())
            );
    public static final Codec<Style> STYLE = ExtraCodecs.JSON.flatXmap(jsonElement -> {
        try {
            return DataResult.success(GSON.fromJson(jsonElement, Style.class));
        } catch (JsonParseException var2) {
            return DataResult.error(var2::getMessage);
        }
    }, component -> {
        try {
            return DataResult.success(GSON.toJsonTree(component));
        } catch (IllegalArgumentException var2) {
            return DataResult.error(var2::getMessage);
        }
    });

    private static SoundSource getSoundSourceByName(String name) {
        for (SoundSource value : SoundSource.values()) {
            if (value.getName().equals(name))
                return value;
        }
        throw new IllegalArgumentException("Unknown sound source: " + name);
    }

    public static <K, V> Codec<Map<K, V>> dispatchMap(Codec<K> keyCodec, Function<K, Codec<? extends V>> elementCodec) {
        return new DynamicMapCodec<>(keyCodec, elementCodec);
    }

    public static <T> Codec<Holder<T>> holderCodec(RegistryReader<T> registry) {
        Supplier<Codec<ResourceKey<T>>> keyCodecSupplier = NarakaUtils.memoize(() -> ResourceKey.codec(registry.registryKey()));
        return Codec.of(new Encoder<>() {
            @Override
            public <R> DataResult<R> encode(Holder<T> input, DynamicOps<R> ops, R prefix) {
                Codec<ResourceKey<T>> keyCodec = keyCodecSupplier.get();
                return input.unwrapKey()
                        .map(key -> keyCodec.encode(key, ops, prefix))
                        .orElseGet(() -> DataResult.error(() -> "Holder is not bound"));
            }
        }, new Decoder<>() {
            @Override
            public <R> DataResult<Pair<Holder<T>, R>> decode(DynamicOps<R> ops, R input) {
                Codec<ResourceKey<T>> keyCodec = keyCodecSupplier.get();
                DataResult<Pair<ResourceKey<T>, R>> result = keyCodec.decode(ops, input);
                return result.flatMap(pair -> {
                    ResourceKey<T> key = pair.getFirst();
                    return registry.getHolder(key).<DataResult<Pair<Holder<T>, R>>>map(tReference -> DataResult.success(
                                    Pair.of(tReference, pair.getSecond()))
                            )
                            .orElseGet(() -> DataResult.error(() -> "Key %s not found from %s".formatted(key, registry.registryKey())));
                });
            }
        });
    }

    private record DynamicMapCodec<K, V>(Codec<K> keyCodec, Function<K, Codec<? extends V>> elementCodec)
            implements Codec<Map<K, V>> {
        private Codec<? extends V> forDecode(K key) {
            return elementCodec.apply(key);
        }

        @SuppressWarnings("unchecked")
        private Codec<V> forEncode(K key) {
            return (Codec<V>) elementCodec.apply(key);
        }

        private <T> DataResult<Map<K, V>> decode(final DynamicOps<T> ops, final MapLike<T> input) {
            final ImmutableMap.Builder<K, V> read = ImmutableMap.builder();
            final ImmutableList.Builder<Pair<T, T>> failed = ImmutableList.builder();

            final DataResult<Unit> result = input.entries().reduce(
                    DataResult.success(Unit.INSTANCE, Lifecycle.stable()),
                    (r, pair) -> {
                        final DataResult<K> k = keyCodec.parse(ops, pair.getFirst());
                        Optional<K> optionalKey = k.result();
                        if (optionalKey.isEmpty())
                            return r;
                        final DataResult<? extends V> v = forDecode(optionalKey.get()).parse(ops, pair.getSecond());

                        final DataResult<Pair<K, V>> entry = k.apply2stable(Pair::of, v);
                        entry.error().ifPresent(e -> failed.add(pair));

                        return r.apply2stable((u, p) -> {
                            read.put(p.getFirst(), p.getSecond());
                            return u;
                        }, entry);
                    },
                    (r1, r2) -> r1.apply2stable((u1, u2) -> u1, r2)
            );

            final Map<K, V> elements = read.build();
            final T errors = ops.createMap(failed.build().stream());

            return result.map(unit -> elements).setPartial(elements).mapError(e -> e + " missed input: " + errors);
        }

        private <T> RecordBuilder<T> encode(final Map<K, V> input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
            for (final Map.Entry<K, V> entry : input.entrySet()) {
                K key = entry.getKey();
                prefix.add(keyCodec.encodeStart(ops, entry.getKey()), forEncode(key).encodeStart(ops, entry.getValue()));
            }
            return prefix;
        }

        @Override
        public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> ops, T input) {
            return ops.getMap(input).flatMap(map -> decode(ops, map)).map(r -> Pair.of(r, input));
        }

        @Override
        public <T> DataResult<T> encode(Map<K, V> input, DynamicOps<T> ops, T prefix) {
            return encode(input, ops, ops.mapBuilder()).build(prefix);
        }
    }
}
