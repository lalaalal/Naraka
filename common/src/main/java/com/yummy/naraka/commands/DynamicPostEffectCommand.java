package com.yummy.naraka.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.commands.arguments.DynamicPostEffectArgument;
import com.yummy.naraka.core.posteffects.DynamicPostEffectType;
import com.yummy.naraka.core.posteffects.PostEffectConfig;
import com.yummy.naraka.data.lang.LanguageKey;
import com.yummy.naraka.network.NetworkManager;
import com.yummy.naraka.network.packet.PostEffectConfigPacket;
import com.yummy.naraka.service.NarakaServices;
import com.yummy.naraka.util.JobManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public class DynamicPostEffectCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("dynamic_posteffect")
                .then(Commands.argument("players", EntityArgument.players())
                        .then(Commands.argument("config", DynamicPostEffectArgument.dynamicPostEffectType())
                                .executes(context -> sendDynamicPostEffectWithDefaultConfig(
                                        context.getSource(),
                                        EntityArgument.getPlayers(context, "players"),
                                        DynamicPostEffectArgument.get(context, "config"),
                                        200
                                ))
                                .then(Commands.argument("duration", TimeArgument.time(1, 1200))
                                        .executes(context -> sendDynamicPostEffectWithDefaultConfig(
                                                context.getSource(),
                                                EntityArgument.getPlayers(context, "players"),
                                                DynamicPostEffectArgument.get(context, "config"),
                                                context.getArgument("duration", Integer.class)
                                        ))
                                )
                        )
                )
        );
    }

    private static int sendDynamicPostEffectWithDefaultConfig(CommandSourceStack source, Collection<ServerPlayer> players, PostEffectConfig config, int duration) {
        DynamicPostEffectType<?> type = config.type();
        Identifier id = type.id();
        NetworkManager.clientbound().send(players, new PostEffectConfigPacket(type.defaultConfig()));
        for (ServerPlayer player : players)
            player.addPostEffect(id);
        registerDynamicPostEffectRemoveJob(id, players, duration);
        source.sendSuccess(() -> Component.translatable(LanguageKey.DYNAMIC_POST_EFFECT_SUCCESS_KEY, type.id().toString(), players.size()), false);
        return players.size();
    }

    public static void registerDynamicPostEffectRemoveJob(Identifier id, Collection<ServerPlayer> players, int duration) {
        NarakaServices.SERVER_JOB_MANAGER.register(
                NarakaMod.identifier("command.dynamic_posteffect." + id.getPath() + ".remove"),
                JobManager.createSimple(duration, _ -> {
                    for (ServerPlayer player : players)
                        player.removePostEffect(id);
                })
        );
    }
}
