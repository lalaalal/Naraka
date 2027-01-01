package com.yummy.naraka.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.yummy.naraka.commands.arguments.DynamicPostEffectArgument;
import com.yummy.naraka.core.posteffects.DynamicPostEffectConfig;
import com.yummy.naraka.data.lang.LanguageKey;
import com.yummy.naraka.world.entity.data.DynamicPostEffectHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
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
                                        DynamicPostEffectArgument.get(context, "config")
                                ))
                        )
                )
        );
    }

    private static int sendDynamicPostEffectWithDefaultConfig(CommandSourceStack source, Collection<ServerPlayer> players, DynamicPostEffectConfig config) {
        DynamicPostEffectHelper.add(players, config);
        source.sendSuccess(() -> Component.translatable(LanguageKey.DYNAMIC_POST_EFFECT_SUCCESS_KEY, config.id().toString(), players.size()), false);
        return players.size();
    }
}
