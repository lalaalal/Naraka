package com.yummy.naraka.world.entity.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yummy.naraka.NarakaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public final class EntityDataType<T, E extends Entity> {
    private final Identifier id;
    private final Supplier<EntityData<T, E>> defaultInstance;
    private final MapCodec<EntityData<T, E>> mapCodec;
    private final StreamCodec<? super RegistryFriendlyByteBuf, EntityData<T, E>> streamCodec;
    private final boolean synchronize;
    private final boolean allowServerboundSynchronize;
    private final boolean required;
    private final boolean noSave;
    private final ClientTicker<T, E> clientTicker;
    private final ServerTicker<T, E> serverTicker;
    private final Class<E> entityType;

    public static <T, E extends Entity> Builder<T, E> builder(Codec<T> codec, Class<E> entityType) {
        return new Builder<>(codec, entityType);
    }

    public static <T> Builder<T, Entity> common(Codec<T> codec) {
        return builder(codec, Entity.class);
    }

    public static <T> Builder<T, LivingEntity> living(Codec<T> codec) {
        return builder(codec, LivingEntity.class);
    }

    public static <T> Builder<T, Player> player(Codec<T> codec) {
        return builder(codec, Player.class);
    }

    private EntityDataType(
            Identifier id,
            Codec<T> codec,
            StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec,
            boolean synchronize,
            boolean allowServerboundSynchronize,
            boolean required,
            boolean noSave,
            Class<E> entityType,
            Function<EntityDataType<T, E>, EntityData<T, E>> defaultInstance,
            ClientTicker<T, E> clientTicker,
            ServerTicker<T, E> serverTicker
    ) {
        this.id = id;
        this.defaultInstance = () -> defaultInstance.apply(this);
        this.entityType = entityType;
        this.mapCodec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                        codec.fieldOf("value").forGetter(EntityData::value)
                ).apply(instance, value -> new EntityData<>(this, value))
        );
        this.streamCodec = streamCodec
                .map(value -> new EntityData<>(this, value), EntityData::value);
        this.synchronize = synchronize;
        this.allowServerboundSynchronize = allowServerboundSynchronize;
        this.required = required;
        this.noSave = noSave;
        this.clientTicker = clientTicker;
        this.serverTicker = serverTicker;
    }

    public Identifier getId() {
        return id;
    }

    public T getDefaultValue() {
        return getDefault().value();
    }

    public EntityData<T, E> getDefault() {
        return defaultInstance.get();
    }

    public String name() {
        return getId().getPath();
    }

    public MapCodec<EntityData<T, E>> mapCodec() {
        return mapCodec;
    }

    public StreamCodec<? super RegistryFriendlyByteBuf, EntityData<T, E>> streamCodec() {
        return streamCodec;
    }

    public boolean shouldSynchronize() {
        return synchronize;
    }

    public boolean allowServerboundSynchronize() {
        return synchronize && allowServerboundSynchronize;
    }

    public boolean required() {
        return required;
    }

    public boolean noSave() {
        return noSave;
    }

    public void tick(Entity entity) {
        getCastedTarget(entity).ifPresent(concreteEntity -> {
            T data = EntityDataHelper.getRawEntityData(concreteEntity, this);
            if (concreteEntity.level() instanceof ServerLevel serverLevel) {
                serverTicker.tick(serverLevel, concreteEntity, data);
            } else {
                clientTicker.tick(concreteEntity.level(), concreteEntity, data);
            }
        });
    }

    public boolean isValidTarget(Entity entity) {
        return entityType.isInstance(entity);
    }

    public Optional<E> getCastedTarget(Entity entity) {
        if (isValidTarget(entity))
            return Optional.of(entityType.cast(entity));
        return Optional.empty();
    }

    public interface ClientTicker<T, E extends Entity> {
        static <T, E extends Entity> ClientTicker<T, E> empty() {
            return (_, _, _) -> {
            };
        }

        void tick(Level level, E entity, T data);
    }

    public interface ServerTicker<T, E extends Entity> {
        static <T, E extends Entity> ServerTicker<T, E> empty() {
            return (_, _, _) -> {
            };
        }

        void tick(ServerLevel level, E entity, T data);
    }

    public static class Builder<T, E extends Entity> {
        private final Codec<T> codec;
        private final Class<E> entityType;
        private Identifier id;
        @Nullable
        private StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
        @Nullable
        private Function<EntityDataType<T, E>, EntityData<T, E>> defaultInstance;
        private ClientTicker<T, E> clientTicker;
        private ServerTicker<T, E> serverTicker;
        private boolean allowServerboundSynchronize;
        private boolean required;
        private boolean noSave;

        private Builder(Codec<T> codec, Class<E> entityType) {
            this.id = NarakaMod.identifier("empty");
            this.codec = codec;
            this.entityType = entityType;
            this.clientTicker = ClientTicker.empty();
            this.serverTicker = ServerTicker.empty();
            this.required = false;
            this.noSave = false;
        }

        public Builder<T, E> id(Identifier id) {
            this.id = id;
            return this;
        }

        public Builder<T, E> defaultValue(Supplier<T> defaultValue) {
            return defaultValue(defaultValue.get());
        }

        public Builder<T, E> defaultValue(T defaultValue) {
            this.defaultInstance = Util.memoize(type -> new EntityData<>(type, defaultValue));
            return this;
        }

        public Builder<T, E> clientTicker(ClientTicker<T, E> clientTicker) {
            this.clientTicker = clientTicker;
            return this;
        }

        public Builder<T, E> serverTicker(ServerTicker<T, E> serverTicker) {
            this.serverTicker = serverTicker;
            return this;
        }

        public Builder<T, E> networkSynchronized(StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
            this.streamCodec = streamCodec;
            return this;
        }

        public Builder<T, E> allowServerboundSynchronize() {
            this.allowServerboundSynchronize = true;
            return this;
        }

        public Builder<T, E> required() {
            this.required = true;
            return this;
        }

        public Builder<T, E> noSave() {
            this.noSave = true;
            return this;
        }

        public EntityDataType<T, E> build() {
            if (defaultInstance == null)
                throw new IllegalStateException("Default value must be set");
            boolean synchronize = (streamCodec != null);
            if (!synchronize)
                streamCodec = ByteBufCodecs.fromCodecWithRegistries(codec);
            allowServerboundSynchronize &= synchronize;
            return new EntityDataType<>(id, codec, streamCodec, synchronize, allowServerboundSynchronize, required, noSave, entityType, defaultInstance, clientTicker, serverTicker);
        }
    }
}
