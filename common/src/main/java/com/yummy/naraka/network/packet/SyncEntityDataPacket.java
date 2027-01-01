package com.yummy.naraka.network.packet;

import com.mojang.serialization.Codec;
import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.network.NetworkManager;
import com.yummy.naraka.world.entity.data.EntityData;
import com.yummy.naraka.world.entity.data.EntityDataExtension;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.UUID;

public record SyncEntityDataPacket(Type<SyncEntityDataPacket> type, UUID uuid, Action action,
                                   List<EntityData<?, ?>> entityData) implements CustomPacketPayload {
    public static final Type<SyncEntityDataPacket> CLIENTBOUND_TYPE = new Type<>(NarakaMod.identifier("sync_entity_data.clientbound"));
    public static final Type<SyncEntityDataPacket> SERVERBOUND_TYPE = new Type<>(NarakaMod.identifier("sync_entity_data.serverbound"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncEntityDataPacket> CLIENTBOUND_CODEC = createCodec(CLIENTBOUND_TYPE);
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncEntityDataPacket> SERVERBOUND_CODEC = createCodec(SERVERBOUND_TYPE);

    private static StreamCodec<RegistryFriendlyByteBuf, SyncEntityDataPacket> createCodec(Type<SyncEntityDataPacket> type) {
        return StreamCodec.composite(
                UUIDUtil.STREAM_CODEC,
                SyncEntityDataPacket::uuid,
                Action.STREAM_CODEC,
                SyncEntityDataPacket::action,
                EntityData.STREAM_CODEC.apply(ByteBufCodecs.list()),
                SyncEntityDataPacket::entityData,
                ((uuid, action, entityData) -> new SyncEntityDataPacket(type, uuid, action, entityData))
        );
    }

    public static SyncEntityDataPacket clientbound(Entity entity, Action action, List<EntityData<?, ?>> entityData) {
        return new SyncEntityDataPacket(CLIENTBOUND_TYPE, entity.getUUID(), action, entityData);
    }

    public static SyncEntityDataPacket clientbound(Entity entity, Action action, EntityData<?, ?> entityData) {
        return clientbound(entity, action, List.of(entityData));
    }


    public static SyncEntityDataPacket serverbound(Entity entity, Action action, List<EntityData<?, ?>> entityData) {
        return new SyncEntityDataPacket(SERVERBOUND_TYPE, entity.getUUID(), action, entityData);
    }

    public static SyncEntityDataPacket serverbound(Entity entity, Action action, EntityData<?, ?> entityData) {
        return serverbound(entity, action, List.of(entityData));
    }

    @Override
    public Type<SyncEntityDataPacket> type() {
        return type;
    }

    public void handle(NetworkManager.Context context) {
        this.action.sync(this, context);
    }

    private static void loadEntityData(SyncEntityDataPacket packet, NetworkManager.Context context) {
        Entity entity = context.level().getEntity(packet.uuid());
        if (entity instanceof EntityDataExtension entityDataExtension)
            entityDataExtension.naraka$loadEntityData(packet.entityData());
    }

    private static void removeGivenEntityData(SyncEntityDataPacket packet, NetworkManager.Context context) {
        Entity entity = context.level().getEntity(packet.uuid());
        if (entity instanceof EntityDataExtension entityDataExtension)
            entityDataExtension.naraka$removeEntityData(packet.entityData(), false);
    }

    public enum Action implements StringRepresentable {
        LOAD(SyncEntityDataPacket::loadEntityData),
        REMOVE_GIVEN(SyncEntityDataPacket::removeGivenEntityData);

        public static final Codec<Action> CODEC = StringRepresentable.fromEnum(Action::values);
        public static final StreamCodec<ByteBuf, Action> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC, NbtAccounter::defaultQuota);

        private final NetworkManager.PacketHandler<SyncEntityDataPacket> action;

        Action(NetworkManager.PacketHandler<SyncEntityDataPacket> action) {
            this.action = action;
        }

        public void sync(SyncEntityDataPacket packet, NetworkManager.Context context) {
            action.handle(packet, context);
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }
}
