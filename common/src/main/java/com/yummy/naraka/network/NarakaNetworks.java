package com.yummy.naraka.network;

import com.yummy.naraka.network.handler.NarakaClientboundEventHandler;
import com.yummy.naraka.network.handler.PostEffectConfigHandler;
import com.yummy.naraka.network.handler.SoundControlHandler;
import com.yummy.naraka.network.handler.SyncProgressOverlayExtensionHandler;
import com.yummy.naraka.network.packet.*;

public class NarakaNetworks {
    public static void initialize() {
        NetworkManager.clientbound().define(SyncEntityDataPacket.CLIENTBOUND_TYPE, SyncEntityDataPacket.CLIENTBOUND_CODEC);
        NetworkManager.clientbound().define(SyncAnimationPacket.TYPE, SyncAnimationPacket.CODEC);
        NetworkManager.clientbound().define(SyncAfterimagePacket.TYPE, SyncAfterimagePacket.CODEC);
        NetworkManager.clientbound().define(SyncPlayerMovementPacket.TYPE, SyncPlayerMovementPacket.CODEC);
        NetworkManager.clientbound().define(NarakaClientboundEntityEventPacket.TYPE, NarakaClientboundEntityEventPacket.CODEC);
        NetworkManager.clientbound().define(NarakaClientboundEventPacket.TYPE, NarakaClientboundEventPacket.CODEC);
        NetworkManager.clientbound().define(AddBeamEffectPacket.TYPE, AddBeamEffectPacket.CODEC);
        NetworkManager.clientbound().define(SyncProgressOverlayExtensionPacket.TYPE, SyncProgressOverlayExtensionPacket.CODEC);
        NetworkManager.clientbound().define(SoundControlPacket.TYPE, SoundControlPacket.CODEC);
        NetworkManager.clientbound().define(PostEffectConfigPacket.TYPE, PostEffectConfigPacket.CODEC);

        NetworkManager.serverbound().define(SyncEntityDataPacket.SERVERBOUND_TYPE, SyncEntityDataPacket.SERVERBOUND_CODEC);
        NetworkManager.serverbound().define(SkillRequestPacket.TYPE, SkillRequestPacket.CODEC);

        initializeServer();
    }

    public static void initializeClient() {
        NetworkManager.clientbound().register(SyncEntityDataPacket.CLIENTBOUND_TYPE, SyncEntityDataPacket.CLIENTBOUND_CODEC, SyncEntityDataPacket::handle);
        NetworkManager.clientbound().register(SyncAnimationPacket.TYPE, SyncAnimationPacket.CODEC, SyncAnimationPacket::handle);
        NetworkManager.clientbound().register(SyncAfterimagePacket.TYPE, SyncAfterimagePacket.CODEC, SyncAfterimagePacket::handle);
        NetworkManager.clientbound().register(SyncPlayerMovementPacket.TYPE, SyncPlayerMovementPacket.CODEC, SyncPlayerMovementPacket::handle);
        NetworkManager.clientbound().register(NarakaClientboundEntityEventPacket.TYPE, NarakaClientboundEntityEventPacket.CODEC, NarakaClientboundEventHandler::handleEntityEvent);
        NetworkManager.clientbound().register(NarakaClientboundEventPacket.TYPE, NarakaClientboundEventPacket.CODEC, NarakaClientboundEventHandler::handleEvent);
        NetworkManager.clientbound().register(AddBeamEffectPacket.TYPE, AddBeamEffectPacket.CODEC, AddBeamEffectPacket::handle);
        NetworkManager.clientbound().register(SyncProgressOverlayExtensionPacket.TYPE, SyncProgressOverlayExtensionPacket.CODEC, SyncProgressOverlayExtensionHandler::handle);
        NetworkManager.clientbound().register(SoundControlPacket.TYPE, SoundControlPacket.CODEC, SoundControlHandler::handle);
        NetworkManager.clientbound().register(PostEffectConfigPacket.TYPE, PostEffectConfigPacket.CODEC, PostEffectConfigHandler::handle);
    }

    public static void initializeServer() {
        NetworkManager.serverbound().register(SyncEntityDataPacket.SERVERBOUND_TYPE, SyncEntityDataPacket.SERVERBOUND_CODEC, SyncEntityDataPacket::handle);
        NetworkManager.serverbound().register(SkillRequestPacket.TYPE, SkillRequestPacket.CODEC, SkillRequestPacket::handle);
    }
}
