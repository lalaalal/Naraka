package com.yummy.naraka.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.yummy.naraka.core.posteffects.PostEffectConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class DynamicPostEffectArgument implements SerializableArgument<PostEffectConfig> {
    public static final DynamicPostEffectArgument INSTANCE = new DynamicPostEffectArgument();
    public static final SerializableArgument.Type<DynamicPostEffectArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    public static ArgumentType<PostEffectConfig> dynamicPostEffectType() {
        return INSTANCE.toBrigadier();
    }

    public static PostEffectConfig get(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, PostEffectConfig.class);
    }

    @Override
    public PostEffectConfig parse(StringReader reader, ParseContext context) throws CommandSyntaxException {
        return new PostEffectConfigParser(context).parse(reader);
    }

    @Override
    public Type<? extends SerializableArgument<PostEffectConfig>> type() {
        return TYPE;
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        return new PostEffectConfigParser(context.getSource()).suggestions(context, builder);
    }

    @Override
    public Collection<String> getExamples() {
        return SerializableArgument.super.getExamples();
    }
}
