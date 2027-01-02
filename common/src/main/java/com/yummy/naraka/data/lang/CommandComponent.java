package com.yummy.naraka.data.lang;

import net.minecraft.network.chat.Component;

public record CommandComponent(String prefix, String command) {
    public static CommandComponent command(String name) {
        return new CommandComponent("command", name);
    }

    public static CommandComponent argument(String name) {
        return new CommandComponent("argument", name);
    }

    private String baseKey() {
        return prefix + "." + command;
    }

    public CommandComponent sub(String subCommand) {
        return new CommandComponent(prefix, command + "." + subCommand);
    }

    public String key(String suffix) {
        return baseKey() + "." + suffix;
    }

    public String successKey() {
        return baseKey() + ".success";
    }

    public String successKey(String suffix) {
        return baseKey() + ".success." + suffix;
    }

    public String failedKey() {
        return baseKey() + ".failed";
    }

    public String failedKey(String suffix) {
        return baseKey() + ".failed." + suffix;
    }

    public Component component(String suffix, Object... args) {
        return Component.translatable(key(suffix), args);
    }

    public Component success(Object... args) {
        return Component.translatable(successKey(), args);
    }

    public Component success(String suffix, Object... args) {
        return Component.translatable(successKey(suffix), args);
    }

    public Component failed(Object... args) {
        return Component.translatable(failedKey(), args);
    }

    public Component failed(String suffix, Object... args) {
        return Component.translatable(failedKey(suffix), args);
    }
}
