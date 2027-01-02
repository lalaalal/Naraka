package com.yummy.naraka.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.data.lang.LanguageKey;
import com.yummy.naraka.world.entity.data.EntityDataHelper;
import com.yummy.naraka.world.entity.data.NarakaEntityDataTypes;
import com.yummy.naraka.world.entity.data.Stigma;
import com.yummy.naraka.world.entity.data.StigmaHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collection;
import java.util.Set;

public class StigmaCommand {
    private static final CommandResponseTracker.MessagesWithArg<LivingEntity, Integer> RESPONSE_SET = CommandResponseTracker.messages(
            new SimpleCommandExceptionType(LanguageKey.STIGMA_SET.failed()),
            (entity, _, stigma) -> LanguageKey.STIGMA_SET.success("single", entity.getDisplayName(), stigma),
            (entityCount, _, stigma) -> LanguageKey.STIGMA_SET.success("multiple", entityCount, stigma)
    );
    private static final CommandResponseTracker.Messages<LivingEntity> RESPONSE_INCREASE = CommandResponseTracker.messages(
            new SimpleCommandExceptionType(LanguageKey.STIGMA_INCREASE.failed()),
            (entity, _) -> LanguageKey.STIGMA_INCREASE.success("single", entity.getDisplayName()),
            (entityCount, _) -> LanguageKey.STIGMA_INCREASE.success("multiple", entityCount)
    );
    private static final CommandResponseTracker.MessagesWithArg<LivingEntity, LivingEntity> RESPONSE_CONSUME = CommandResponseTracker.messages(
            new SimpleCommandExceptionType(LanguageKey.STIGMA_CONSUME.failed()),
            (entity, _, causingEntity) -> LanguageKey.STIGMA_CONSUME.success("single", causingEntity.getDisplayName(), entity.getDisplayName()),
            (entityCount, _, causingEntity) -> LanguageKey.STIGMA_CONSUME.success("multiple", causingEntity.getDisplayName(), entityCount)
    );
    private static final CommandResponseTracker.Messages<LivingEntity> RESPONSE_REMOVE = CommandResponseTracker.messages(
            new SimpleCommandExceptionType(LanguageKey.STIGMA_REMOVE.failed()),
            (entity, _) -> LanguageKey.STIGMA_REMOVE.success("single", entity.getDisplayName()),
            (entityCount, _) -> LanguageKey.STIGMA_REMOVE.success("multiple", entityCount)
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("stigma")
                .then(Commands.literal("get")
                        .executes(context -> getStigma(
                                context.getSource(),
                                context.getSource().getEntityOrException()
                        ))
                        .then(Commands.argument("target", EntityArgument.entity())
                                .executes(context -> getStigma(
                                        context.getSource(),
                                        EntityArgument.getEntity(context, "target")
                                ))
                        )
                )
                .then(Commands.literal("set")
                        .then(Commands.argument("value", IntegerArgument.integer(0, Stigma.MAX_STIGMA))
                                .executes(context -> setStigma(
                                        context.getSource(),
                                        Set.of(context.getSource().getEntityOrException()),
                                        IntegerArgument.getInteger(context, "value"),
                                        context.getSource().getEntityOrException()
                                ))
                                .then(Commands.argument("target", EntityArgument.entities())
                                        .executes(context -> setStigma(
                                                context.getSource(),
                                                EntityArgument.getEntities(context, "target"),
                                                IntegerArgument.getInteger(context, "value"),
                                                context.getSource().getEntityOrException()
                                        ))
                                        .then(Commands.argument("cause", EntityArgument.entity())
                                                .executes(context -> setStigma(
                                                        context.getSource(),
                                                        EntityArgument.getEntities(context, "target"),
                                                        IntegerArgument.getInteger(context, "value"),
                                                        EntityArgument.getEntity(context, "cause")
                                                ))
                                        )
                                )
                        )
                )
                .then(Commands.literal("remove")
                        .executes(context -> removeStigma(
                                context.getSource(),
                                Set.of(context.getSource().getEntityOrException())
                        ))
                        .then(Commands.argument("target", EntityArgument.entities())
                                .executes(context -> removeStigma(
                                        context.getSource(),
                                        EntityArgument.getEntities(context, "target")
                                ))
                        )
                )
                .then(Commands.literal("consume")
                        .executes(context -> consumeStigma(
                                context.getSource(),
                                Set.of(context.getSource().getEntityOrException()),
                                context.getSource().getEntityOrException()
                        ))
                        .then(Commands.argument("target", EntityArgument.entities())
                                .executes(context -> consumeStigma(
                                        context.getSource(),
                                        EntityArgument.getEntities(context, "target"),
                                        context.getSource().getEntityOrException()
                                ))
                                .then(Commands.argument("cause", EntityArgument.entity())
                                        .executes(context -> consumeStigma(
                                                context.getSource(),
                                                EntityArgument.getEntities(context, "target"),
                                                EntityArgument.getEntity(context, "cause")
                                        ))
                                )
                        )
                )
                .then(Commands.literal("increase")
                        .executes(context -> increaseStigma(
                                context.getSource(),
                                Set.of(context.getSource().getEntityOrException()),
                                context.getSource().getEntityOrException()
                        ))
                        .then(Commands.argument("target", EntityArgument.entities())
                                .executes(context -> increaseStigma(
                                        context.getSource(),
                                        EntityArgument.getEntities(context, "target"),
                                        context.getSource().getEntityOrException()
                                ))
                                .then(Commands.argument("cause", EntityArgument.entities())
                                        .executes(context -> increaseStigma(
                                                context.getSource(),
                                                EntityArgument.getEntities(context, "target"),
                                                EntityArgument.getEntity(context, "cause")
                                        ))
                                )
                        )
                )
                .then(Commands.literal("disable")
                        .executes(context -> {
                            NarakaConfig.COMMON.enableStigma.set(false);
                            NarakaConfig.COMMON.saveValues();
                            context.getSource().sendSuccess(LanguageKey.STIGMA_DISABLE::success, true);
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("enable")
                        .executes(context -> {
                            NarakaConfig.COMMON.enableStigma.set(true);
                            NarakaConfig.COMMON.saveValues();
                            context.getSource().sendSuccess(LanguageKey.STIGMA_ENABLE::success, true);
                            return Command.SINGLE_SUCCESS;
                        })
                )
        );
    }

    private static int getStigma(CommandSourceStack source, Entity entity) throws CommandSyntaxException {
        LivingEntity livingEntity = NarakaCommands.getLivingEntity(entity);
        source.sendSuccess(() -> LanguageKey.STIGMA_GET.success(livingEntity.getName(), StigmaHelper.get(livingEntity).value()), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int setStigma(CommandSourceStack source, Collection<? extends Entity> targets, int value, Entity cause) throws CommandSyntaxException {
        CommandResponseTracker<LivingEntity> tracker = CommandResponseTracker.create();
        LivingEntity livingCause = NarakaCommands.getLivingEntity(cause);

        for (Entity target : targets) {
            LivingEntity livingTarget = NarakaCommands.getLivingEntity(target);
            EntityDataHelper.setEntityData(livingTarget, NarakaEntityDataTypes.STIGMA.get(), new Stigma(value, livingCause));
            tracker.track(livingTarget);
        }
        return tracker.sendFeedback(source, true, RESPONSE_SET, value);
    }

    private static int increaseStigma(CommandSourceStack source, Collection<? extends Entity> targets, Entity cause) throws CommandSyntaxException {
        CommandResponseTracker<LivingEntity> tracker = CommandResponseTracker.create();
        LivingEntity livingCause = NarakaCommands.getLivingEntity(cause);

        for (Entity target : targets) {
            LivingEntity livingTarget = NarakaCommands.getLivingEntity(target);
            StigmaHelper.increaseStigma(source.getLevel(), livingTarget, livingCause);
            tracker.track(livingTarget);
        }

        return tracker.sendFeedback(source, true, RESPONSE_INCREASE);
    }

    private static int consumeStigma(CommandSourceStack source, Collection<? extends Entity> targets, Entity cause) throws CommandSyntaxException {
        CommandResponseTracker<LivingEntity> tracker = CommandResponseTracker.create();
        LivingEntity livingCause = NarakaCommands.getLivingEntity(cause);

        for (Entity target : targets) {
            LivingEntity livingTarget = NarakaCommands.getLivingEntity(target);
            Stigma stigma = StigmaHelper.get(livingTarget);
            if (stigma.value() > 0) {
                Stigma result = stigma.consume(source.getLevel(), livingTarget, livingCause);
                EntityDataHelper.setEntityData(livingTarget, NarakaEntityDataTypes.STIGMA.get(), result);
                tracker.track(livingTarget);
            }
        }

        return tracker.sendFeedback(source, true, RESPONSE_CONSUME, livingCause);
    }

    private static int removeStigma(CommandSourceStack source, Collection<? extends Entity> targets) throws CommandSyntaxException {
        CommandResponseTracker<LivingEntity> tracker = CommandResponseTracker.create();

        for (Entity target : targets) {
            LivingEntity livingEntity = NarakaCommands.getLivingEntity(target);
            EntityDataHelper.removeEntityData(livingEntity, NarakaEntityDataTypes.STIGMA.get());
            tracker.track(livingEntity);
        }

        return tracker.sendFeedback(source, true, RESPONSE_REMOVE);
    }
}
