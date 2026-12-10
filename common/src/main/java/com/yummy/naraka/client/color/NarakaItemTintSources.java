package com.yummy.naraka.client.color;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.client.core.ClientRegistryProxy;
import net.minecraft.client.core.registries.ClientRegistries;

public class NarakaItemTintSources {
    public static void initialize() {
        ClientRegistryProxy.register(ClientRegistries.ITEM_TINT_SOURCE_TYPE, NarakaMod.identifier("rainbow"), () -> RainbowTintSource.MAP_CODEC);
        ClientRegistryProxy.register(ClientRegistries.ITEM_TINT_SOURCE_TYPE, NarakaMod.identifier("custom_model_tint"), () -> CustomModelTintSource.MAP_CODEC);
    }
}
