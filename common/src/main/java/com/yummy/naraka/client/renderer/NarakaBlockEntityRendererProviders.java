package com.yummy.naraka.client.renderer;

import com.yummy.naraka.client.core.ClientRegistryProxy;
import com.yummy.naraka.client.renderer.blockentity.NarakaPortalBlockEntityRenderer;
import com.yummy.naraka.client.renderer.blockentity.SoulSmithingBlockEntityRenderer;
import com.yummy.naraka.client.renderer.blockentity.SoulStabilizerBlockEntityRenderer;
import com.yummy.naraka.world.block.entity.NarakaBlockEntityTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class NarakaBlockEntityRendererProviders {
    public static void initialize() {
        register(NarakaBlockEntityTypes.SOUL_STABILIZER, SoulStabilizerBlockEntityRenderer::new);
        register(NarakaBlockEntityTypes.SOUL_SMITHING, SoulSmithingBlockEntityRenderer::new);
        register(NarakaBlockEntityTypes.NARAKA_PORTAL, NarakaPortalBlockEntityRenderer::new);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void register(
            final Holder<BlockEntityType<?>> type, final BlockEntityRendererProvider<T, S> renderer
    ) {
        ClientRegistryProxy.register(ClientRegistries.BLOCK_ENTITY_RENDERER, id(type), () -> renderer);
    }

    private static Identifier id(Holder<BlockEntityType<?>> type) {
        return type.unwrapKey()
                .orElseThrow()
                .identifier();
    }
}
