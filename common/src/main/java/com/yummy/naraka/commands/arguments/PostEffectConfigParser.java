package com.yummy.naraka.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.MapLike;
import com.yummy.naraka.core.posteffects.DynamicPostEffectConfig;
import com.yummy.naraka.core.posteffects.DynamicPostEffectType;
import com.yummy.naraka.core.registries.NarakaRegistries;
import com.yummy.naraka.data.lang.LanguageKey;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class PostEffectConfigParser {
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_TYPE = new DynamicCommandExceptionType(
            value -> Component.translatableEscape(LanguageKey.DYNAMIC_POST_EFFECT_ERROR_UNKNOWN_TYPE, value)
    );
    public static final DynamicCommandExceptionType ERROR_MALFORMED_CONFIG = new DynamicCommandExceptionType(
            value -> Component.translatableEscape(LanguageKey.DYNAMIC_POST_EFFECT_ERROR_MALFORMED_CONFIG, value)
    );
    public static final DynamicCommandExceptionType ERROR_REPEATED_CONFIG = new DynamicCommandExceptionType(
            value -> Component.translatableEscape(LanguageKey.DYNAMIC_POST_EFFECT_ERROR_REPEATED_KEYS, value)
    );

    private static final TagParser<Tag> TAG_PARSER = TagParser.create(NbtOps.INSTANCE);

    private final RegistryOps<Tag> ops;
    private SuggestionContext.Provider suggestions = SuggestionContext.Provider.suggestNothing();

    public PostEffectConfigParser(ParseContext context) {
        HolderGetter.Provider registries = context.holderGetters();
        this.ops = RegistryOps.create(NbtOps.INSTANCE, registries);
    }

    public CompletableFuture<Suggestions> suggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        StringReader reader = new StringReader(builder.getInput());
        reader.setCursor(builder.getStart());
        try {
            DynamicPostEffectType<?> type = readType(reader);
            if (reader.canRead()) {
                parseConfig(type, reader);
            } else {
                builder.suggest("{");
                return builder.buildFuture();
            }
        } catch (CommandSyntaxException ignored) {

        }
        return suggestions.getSuggestions(context, builder.createOffset(reader.getCursor()));
    }

    private void suggestType() {
        suggestions = (context, builder) -> context.getSource()
                .suggestRegistryElements(
                        context,
                        NarakaRegistries.Keys.DYNAMIC_POST_EFFECT_TYPE,
                        SuggestionContext.ElementSuggestionType.ELEMENTS,
                        builder
                );
    }

    private void suggestKeys(Set<String> keySet) {
        suggestions = (_, builder) -> {
            return SuggestionContext.suggest(keySet.stream().map(value -> value + ":"), builder);
        };
    }

    private void removeSuggestions() {
        suggestions = SuggestionContext.Provider.suggestNothing();
    }

    public DynamicPostEffectConfig parse(StringReader reader) throws CommandSyntaxException {
        DynamicPostEffectType<?> type = readType(reader);
        if (!reader.canRead())
            return type.defaultConfig();
        Tag configTag = parseConfig(type, reader);
        MapLike<Tag> mapLike = ops.getMap(configTag).getOrThrow();
        return type.codec().decode(ops, mapLike)
                .getOrThrow(message -> ERROR_MALFORMED_CONFIG.createWithContext(reader, message));
    }

    public DynamicPostEffectType<?> readType(StringReader reader) throws CommandSyntaxException {
        suggestType();
        int cursor = reader.getCursor();
        Identifier id = Identifier.read(reader);

        DynamicPostEffectType<?> type = NarakaRegistries.DYNAMIC_POST_EFFECT_TYPE.get(id)
                .orElseThrow(() -> {
                    reader.setCursor(cursor);
                    return ERROR_UNKNOWN_TYPE.createWithContext(reader, id);
                })
                .value();
        removeSuggestions();
        return type;
    }

    private CompoundTag parseConfig(DynamicPostEffectType<?> type, StringReader reader) throws CommandSyntaxException {
        Set<String> readKeys = new HashSet<>();
        Set<String> allowedKeySet = type.codec().keys(NbtOps.INSTANCE)
                .map(Tag::asString)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        removeSuggestions();
        CompoundTag tag = new CompoundTag();

        reader.expect('{');
        suggestKeys(allowedKeySet);
        while (reader.canRead()) {
            reader.skipWhitespace();
            int cursor = reader.getCursor();
            String key = readKey(allowedKeySet, reader);
            if (readKeys.contains(key)) {
                reader.setCursor(cursor);
                throw ERROR_REPEATED_CONFIG.createWithContext(reader, key);
            }
            readKeys.add(key);
            allowedKeySet.remove(key);

            removeSuggestions();
            reader.skipWhitespace();

            Tag value = readValue(reader);
            tag.put(key, value);

            if (reader.peek() != ',') {
                break;
            } else {
                reader.skip();
                suggestKeys(allowedKeySet);
            }
        }

        reader.skipWhitespace();
        reader.expect('}');
        removeSuggestions();

        return tag;
    }

    private String readKey(Set<String> allowedKeySet, StringReader reader) throws CommandSyntaxException {
        int cursor = reader.getCursor();
        StringBuilder stringBuilder = new StringBuilder();
        while (reader.canRead()) {
            reader.skipWhitespace();
            char read = reader.read();
            if (read == ',' || read == '}') {
                reader.setCursor(cursor);
                throw ERROR_MALFORMED_CONFIG.createWithContext(reader, stringBuilder.toString());
            }
            if (read == ':')
                break;
            stringBuilder.append(read);
        }
        String key = stringBuilder.toString();
        if (allowedKeySet.contains(key))
            return key;
        reader.setCursor(cursor);
        throw ERROR_MALFORMED_CONFIG.createWithContext(reader, key);
    }

    private Tag readValue(StringReader reader) throws CommandSyntaxException {
        return TAG_PARSER.parseAsArgument(reader);
    }
}
