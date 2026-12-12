package com.yummy.naraka.client.renderer.blockentity;

import com.yummy.naraka.client.core.ClientRegistryProxy;
import com.yummy.naraka.core.registries.HolderProxy;
import com.yummy.naraka.world.block.entity.NarakaBlockEntityTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class NarakaBlockEntityRendererProviders {
    @SuppressWarnings("NullableProblems")
    public static void initialize() {
        register(NarakaBlockEntityTypes.SOUL_STABILIZER, SoulStabilizerBlockEntityRenderer::new);
        register(NarakaBlockEntityTypes.SOUL_SMITHING, SoulSmithingBlockEntityRenderer::new);
        register(NarakaBlockEntityTypes.NARAKA_PORTAL, NarakaPortalBlockEntityRenderer::new);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void register(
            final HolderProxy<BlockEntityType<?>, BlockEntityType<T>> type, final BlockEntityRendererProvider<T, S> renderer
    ) {
        ClientRegistryProxy.register(ClientRegistries.BLOCK_ENTITY_RENDERER, type.key().identifier(), () -> renderer);
    }
}
