package com.yummy.naraka.event;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.core.component.NarakaDataComponentTypes;
import com.yummy.naraka.core.posteffects.DynamicPostEffectType;
import com.yummy.naraka.core.registries.NarakaRegistries;
import com.yummy.naraka.network.NetworkManager;
import com.yummy.naraka.network.packet.NarakaClientboundEventPacket;
import com.yummy.naraka.service.NarakaServices;
import com.yummy.naraka.util.NarakaItemUtils;
import com.yummy.naraka.world.entity.data.DeathCountHelper;
import com.yummy.naraka.world.entity.data.EntityDataHelper;
import com.yummy.naraka.world.entity.data.NarakaEntityDataTypes;
import com.yummy.naraka.world.item.NarakaItems;
import com.yummy.naraka.world.item.equipmentset.EquipmentSetGroup;
import com.yummy.naraka.world.item.reinforcement.Reinforcement;
import com.yummy.naraka.world.item.reinforcement.ReinforcementEffect;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class NarakaGameEvents {
    public static void initialize() {
        ServerEvents.SERVER_STARTING.register(NarakaGameEvents::onServerStarting);
        ServerEvents.SERVER_STARTED.register(NarakaGameEvents::onServerStarted);
        ServerEvents.SERVER_LEVEL_LOAD.register(NarakaGameEvents::onWorldLoad);
        ServerEvents.SERVER_STOPPING.register(NarakaGameEvents::onServerStopping);
        ServerEvents.SERVER_TICK_POST.register(NarakaGameEvents::onEndTick);

        EntityEvents.PLAYER_JOIN.register(NarakaGameEvents::syncPlayerEntityData);
        EntityEvents.PLAYER_RESPAWN.register(NarakaGameEvents::removeUniformPostEffects);
        EntityEvents.EQUIPMENT_CHANGE.register(NarakaGameEvents::handleReinforcementEffect);
        EntityEvents.EQUIPMENT_CHANGE.register(NarakaGameEvents::handleEquipmentSetEffect);

        LootEvents.MODIFY_LOOT_TABLE.register(NarakaGameEvents::modifyLootTable);
    }

    private static void removeUniformPostEffects(ServerPlayer player) {
        NarakaRegistries.DYNAMIC_POST_EFFECT_TYPE.forEach(type -> {
            player.removePostEffect(type.id());
        });
    }

    private static void syncPlayerEntityData(ServerPlayer player) {
        EntityDataHelper.syncEntityData(player);
        CustomPacketPayload payload = new NarakaClientboundEventPacket(
                NarakaClientboundEventPacket.Event.STOP_HEROBRINE_SKY
        );
        NetworkManager.clientbound().send(player, payload);
        NarakaRegistries.DYNAMIC_POST_EFFECT_TYPE.stream()
                .map(DynamicPostEffectType::id)
                .forEach(player::removePostEffect);
    }

    private static boolean useDeathCount(LivingEntity livingEntity, DamageSource source) {
        return source.is(DamageTypes.GENERIC_KILL) || !DeathCountHelper.useDeathCount(livingEntity);
    }

    private static void onWorldLoad(ServerLevel level) {

    }

    private static void onServerStarting(MinecraftServer server) {

    }

    private static void onServerStarted(MinecraftServer server) {
        if (server.isDedicatedServer())
            NarakaMod.isModLoaded = true;
    }

    private static void onServerStopping(MinecraftServer server) {
        if (server.isDedicatedServer())
            NarakaConfig.stopWatching();
    }

    private static void onEndTick(MinecraftServer server) {
        NarakaServices.SERVER_JOB_MANAGER.tick(server);
    }

    private static void modifyLootTable(ResourceKey<LootTable> key, LootEvents.Context context) {
        if (key.identifier().getPath().contains("chests/village/village_cartographer")) {
            context.addPool(LootPool.lootPool()
                    .when(LootItemRandomChanceCondition.randomChance(0.8f))
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(NarakaItems.SANCTUARY_COMPASS.get()).setWeight(1))
            );
        }
    }

    private static void handleReinforcementEffect(LivingEntity livingEntity, EquipmentSlot equipmentSlot, ItemStack previousStack, ItemStack currentStack) {
        if (Reinforcement.get(previousStack) == Reinforcement.get(currentStack)) {
            NarakaItemUtils.checkAndUpdateReinforcementEffects(livingEntity, equipmentSlot, currentStack,
                    ReinforcementEffect::onEquippedItemChanged);
            return;
        }

        NarakaItemUtils.updateReinforcementEffects(livingEntity, equipmentSlot, previousStack,
                ReinforcementEffect::onUnequipped);
        NarakaItemUtils.checkAndUpdateReinforcementEffects(livingEntity, equipmentSlot, currentStack,
                ReinforcementEffect::onEquipped);
    }

    private static void handleEquipmentSetEffect(LivingEntity livingEntity, EquipmentSlot equipmentSlot, ItemStack previousStack, ItemStack currentStack) {
        previousStack.getOrDefault(NarakaDataComponentTypes.EQUIPMENT_SET_GROUP.get(), EquipmentSetGroup.EMPTY)
                .update(livingEntity);
        currentStack.getOrDefault(NarakaDataComponentTypes.EQUIPMENT_SET_GROUP.get(), EquipmentSetGroup.EMPTY)
                .update(livingEntity);
        EntityDataHelper.getRawEntityData(livingEntity, NarakaEntityDataTypes.ACTIVE_EQUIPMENT_SET_GROUP.get())
                .update(livingEntity);
    }
}
