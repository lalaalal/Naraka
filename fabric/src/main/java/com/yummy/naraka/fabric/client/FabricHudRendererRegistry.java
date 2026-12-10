package com.yummy.naraka.fabric.client;

import com.yummy.naraka.client.gui.hud.HudRenderer;
import com.yummy.naraka.client.init.HudRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

public final class FabricHudRendererRegistry implements HudRendererRegistry.Registrar {
    @Override
    public void registerPreLayer(Identifier id, Supplier<HudRenderer> factory) {
        HudElementRegistry.attachElementBefore(VanillaHudElements.MISC_OVERLAYS, id, wrap(factory));
    }

    @Override
    public void registerPostLayer(Identifier id, Supplier<HudRenderer> factory) {
        HudElementRegistry.addLast(id, wrap(factory));
    }

    private static HudElement wrap(Supplier<HudRenderer> factory) {
        HudRenderer hudRenderer = factory.get();
        return graphics -> {
            DeltaTracker deltaTracker = Minecraft.getInstance().getDeltaTracker();
            hudRenderer.render(graphics, deltaTracker);
        };
    }
}
