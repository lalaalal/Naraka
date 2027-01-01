package com.yummy.naraka.commands.arguments;

import com.yummy.naraka.core.registries.RegistryProxy;
import net.minecraft.core.registries.Registries;

public class NarakaSerializableArgumentTypes {
    public static void initialize() {
        RegistryProxy.register(Registries.COMMAND_ARGUMENT_TYPE, "dynamic_posteffect", () -> DynamicPostEffectArgument.TYPE);
    }
}
