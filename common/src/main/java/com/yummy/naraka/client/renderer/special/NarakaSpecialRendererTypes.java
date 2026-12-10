package com.yummy.naraka.client.renderer.special;

import com.mojang.serialization.MapCodec;
import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.client.core.ClientRegistryProxy;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;

public class NarakaSpecialRendererTypes {
    public static void initialize() {
        register(NarakaMod.identifier("soul_stabilizer"), SoulStabilizerSpecialRenderer.Unbaked.CODEC);
        register(NarakaMod.identifier("soul_smithing_block"), SoulSmithingBlockSpecialRenderer.Unbaked.CODEC);
        register(NarakaMod.identifier("spear"), SpearSpecialRenderer.Unbaked.CODEC);
        register(NarakaMod.identifier("spear_of_longinus"), SpearOfLonginusSpecialRenderer.Unbaked.CODEC);
    }

    private static void register(Identifier id, MapCodec<? extends SpecialModelRenderer.Unbaked<?>> type) {
        ClientRegistryProxy.register(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, id, () -> type);
    }
}
