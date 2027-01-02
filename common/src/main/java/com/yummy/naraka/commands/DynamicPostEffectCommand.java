package com.yummy.naraka.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.yummy.naraka.commands.arguments.DynamicPostEffectArgument;
import com.yummy.naraka.core.posteffects.DynamicPostEffectConfig;
import com.yummy.naraka.world.entity.data.DynamicPostEffectHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class DynamicPostEffectCommand {
    private static final SimpleCommandExceptionType ERROR_ADD_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.posteffect.add.failed"));
    private static final SimpleCommandExceptionType ERROR_CLEAR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.posteffect.clear.failed"));
    private static final SimpleCommandExceptionType ERROR_REMOVE_FAILED = new SimpleCommandExceptionType(
            Component.translatable("commands.posteffect.remove.failed")
    );
    private static final CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier> RESPONSE_ADD = CommandResponseTracker.messages(
            ERROR_ADD_FAILED,
            (entity, _, posteffect) -> Component.translatable("commands.posteffect.add.success.single", Component.translationArg(posteffect), entity.getDisplayName()),
            (entityCount, _, posteffect) -> Component.translatable("commands.posteffect.add.success.multiple", Component.translationArg(posteffect), entityCount)
    );
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_CLEAR = CommandResponseTracker.messages(
            ERROR_CLEAR_FAILED,
            (entity, _) -> Component.translatable("commands.posteffect.clear.success.single", entity.getDisplayName()),
            (entityCount, _) -> Component.translatable("commands.posteffect.clear.success.multiple", entityCount)
    );
    private static final CommandResponseTracker.MessagesWithArg<ServerPlayer, Identifier> RESPONSE_REMOVE = CommandResponseTracker.messages(
            ERROR_REMOVE_FAILED,
            (entity, _, posteffect) -> Component.translatable(
                    "commands.posteffect.remove.success.single", Component.translationArg(posteffect), entity.getDisplayName()
            ),
            (entityCount, _, posteffect) -> Component.translatable("commands.posteffect.remove.success.multiple", Component.translationArg(posteffect), entityCount)
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("dynamic_posteffect")
                .then(Commands.literal("add")
                        .then(Commands.argument("players", EntityArgument.players())
                                .then(Commands.argument("config", DynamicPostEffectArgument.dynamicPostEffectType())
                                        .executes(context -> addDynamicPostEffect(
                                                context.getSource(),
                                                EntityArgument.getPlayers(context, "players"),
                                                DynamicPostEffectArgument.get(context, "config")
                                        ))
                                )
                        )
                )
                .then(Commands.literal("clear")
                        .then(Commands.argument("players", EntityArgument.players())
                                .executes(context -> clearDynamicPostEffects(
                                        context.getSource(),
                                        EntityArgument.getPlayers(context, "players")
                                ))
                        )
                )
                .then(Commands.literal("list")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> listDynamicPostEffects(
                                        context.getSource(),
                                        EntityArgument.getPlayer(context, "player")
                                ))
                        )
                )
                .then(Commands.literal("remove")
                        .then(Commands.argument("players", EntityArgument.players())
                                .then(Commands.argument("dynamic_posteffect", IdentifierArgument.id())
                                        .executes(context -> removePostEffect(
                                                context.getSource(),
                                                EntityArgument.getPlayers(context, "players"),
                                                IdentifierArgument.getId(context, "dynamic_posteffect")
                                        ))
                                )
                        )
                )
        );
    }

    private static int addDynamicPostEffect(CommandSourceStack source, Collection<ServerPlayer> players, DynamicPostEffectConfig config) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();

        for (ServerPlayer player : players)
            tracker.track(player, DynamicPostEffectHelper.add(player, config));

        return tracker.sendFeedback(source, true, RESPONSE_ADD, config.id());
    }

    private static int clearDynamicPostEffects(CommandSourceStack source, Collection<ServerPlayer> players) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();

        for (ServerPlayer player : players)
            DynamicPostEffectHelper.set(player, List.of());

        return tracker.sendFeedback(source, true, RESPONSE_CLEAR);
    }

    private static int listDynamicPostEffects(CommandSourceStack source, ServerPlayer player) {
        List<Identifier> postEffects = DynamicPostEffectHelper.getIds(player).toList();
        if (postEffects.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.posteffect.list.empty", player.getDisplayName()), false);
        } else {
            String names = postEffects.stream().map(Identifier::toString)
                    .collect(Collectors.joining(", "));
            source.sendSuccess(() -> Component.translatable("commands.posteffect.list.success", player.getDisplayName(), postEffects.size(), names), false);
        }

        return postEffects.size();
    }

    private static int removePostEffect(final CommandSourceStack source, final Collection<ServerPlayer> players, final Identifier id) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();

        for (ServerPlayer player : players)
            tracker.track(player, DynamicPostEffectHelper.remove(player, id));

        return tracker.sendFeedback(source, true, RESPONSE_REMOVE, id);
    }
}
