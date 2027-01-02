package com.yummy.naraka.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.yummy.naraka.data.lang.LanguageKey;
import com.yummy.naraka.world.entity.data.LockedHealthHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collection;
import java.util.List;

public class LockHealthCommand {
    private static final CommandResponseTracker.MessagesWithArg<LivingEntity, Integer> RESPONSE_LOCK = CommandResponseTracker.messages(
            new SimpleCommandExceptionType(LanguageKey.LOCK_HEALTH_LOCK.failed()),
            (entity, _, value) -> LanguageKey.LOCK_HEALTH_LOCK.success("single", entity.getDisplayName(), value),
            (entityCount, _, value) -> LanguageKey.LOCK_HEALTH_LOCK.success("multiple", entityCount, value)
    );
    private static final CommandResponseTracker.Messages<LivingEntity> RESPONSE_REMOVE = CommandResponseTracker.messages(
            new SimpleCommandExceptionType(LanguageKey.LOCK_HEALTH_REMOVE.failed()),
            (entity, _) -> LanguageKey.LOCK_HEALTH_REMOVE.success("single", entity.getDisplayName()),
            (entityCount, _) -> LanguageKey.LOCK_HEALTH_REMOVE.success("multiple", entityCount)
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("lockhealth")
                .then(Commands.literal("lock")
                        .then(Commands.argument("value", IntegerArgument.integer(0))
                                .executes(context -> lockHealth(
                                        context.getSource(),
                                        List.of(context.getSource().getEntityOrException()),
                                        IntegerArgument.getInteger(context, "value")
                                ))
                        )
                )
                .then(Commands.literal("remove")
                        .executes(context -> removeLockHealth(
                                context.getSource(),
                                List.of(context.getSource().getEntityOrException())
                        ))
                )
                .then(Commands.argument("targets", EntityArgument.entities())
                        .then(Commands.literal("lock")
                                .then(Commands.argument("value", IntegerArgument.integer(0))
                                        .executes(context -> lockHealth(
                                                context.getSource(),
                                                EntityArgument.getEntities(context, "targets"),
                                                IntegerArgument.getInteger(context, "value")
                                        ))
                                )
                        )
                        .then(Commands.literal("remove")
                                .executes(context -> removeLockHealth(
                                        context.getSource(),
                                        EntityArgument.getEntities(context, "targets")
                                ))
                        )
                )
        );
    }

    private static int lockHealth(CommandSourceStack source, Collection<? extends Entity> targets, int value) throws CommandSyntaxException {
        CommandResponseTracker<LivingEntity> tracker = CommandResponseTracker.create();

        for (Entity target : targets) {
            LivingEntity livingEntity = NarakaCommands.getLivingEntity(target);
            LockedHealthHelper.lock(livingEntity, value);
            tracker.track(livingEntity);
        }

        return tracker.sendFeedback(source, true, RESPONSE_LOCK, value);
    }

    private static int removeLockHealth(CommandSourceStack source, Collection<? extends Entity> targets) throws CommandSyntaxException {
        CommandResponseTracker<LivingEntity> tracker = CommandResponseTracker.create();

        for (Entity target : targets) {
            LivingEntity livingEntity = NarakaCommands.getLivingEntity(target);
            LockedHealthHelper.release(livingEntity);
        }

        return tracker.sendFeedback(source, true, RESPONSE_REMOVE);
    }
}
