package com.yummy.naraka.world.entity.data;

import com.yummy.naraka.core.posteffects.DynamicPostEffectConfig;
import com.yummy.naraka.network.NetworkManager;
import com.yummy.naraka.network.packet.PostEffectConfigPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class DynamicPostEffectHelper {
    /**
     * Stores DynamicPostEffect.remainingTick only in serverside.
     * Synchronize the list of effects when some effects are removed.
     */
    public static void serverTick(Level level, Player player, List<DynamicPostEffect> effects) {
        List<DynamicPostEffect> updated = effects.stream()
                .filter(DynamicPostEffect::tick)
                .toList();
        if (updated.size() != effects.size())
            set(player, updated);
    }

    public static void set(Player player, List<DynamicPostEffect> effects) {
        EntityDataHelper.setEntityData(player, NarakaEntityDataTypes.DYNAMIC_POST_EFFECTS.get(), effects);
    }

    public static List<DynamicPostEffect> get(Player player) {
        return EntityDataHelper.getRawEntityData(player, NarakaEntityDataTypes.DYNAMIC_POST_EFFECTS.get());
    }

    public static Stream<Identifier> getIds(Player player) {
        return get(player).stream()
                .map(DynamicPostEffect::id);
    }

    public static boolean add(ServerPlayer player, DynamicPostEffectConfig config) {
        boolean result = add(player, config.id(), Mth.ceil(config.duration()));
        NetworkManager.clientbound().send(player, new PostEffectConfigPacket(config));
        return result;
    }

    public static void add(Collection<ServerPlayer> players, DynamicPostEffectConfig config) {
        for (ServerPlayer player : players)
            add(player, config);
    }

    public static boolean add(Player player, Identifier id, int duration) {
        List<DynamicPostEffect> current = new ArrayList<>(get(player));
        Optional<DynamicPostEffect> optional = current.stream().filter(effect -> effect.id().equals(id))
                .findAny();
        if (optional.isPresent()) {
            optional.get().updateRemainingTick(duration);
            return false;
        } else {
            current.add(new DynamicPostEffect(id, duration));
            set(player, current);
            return true;
        }
    }

    public static void add(List<? extends Player> players, Identifier id, int duration) {
        for (Player player : players)
            add(player, id, duration);
    }

    public static boolean remove(ServerPlayer player, Identifier id) {
        List<DynamicPostEffect> current = get(player);
        List<DynamicPostEffect> updated = current.stream()
                .filter(effect -> !effect.id().equals(id))
                .toList();
        set(player, updated);
        return updated.size() < current.size();
    }
}
