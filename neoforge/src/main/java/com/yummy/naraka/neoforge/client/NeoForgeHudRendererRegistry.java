package com.yummy.naraka.neoforge.client;

import com.yummy.naraka.client.gui.hud.HudRenderer;
import com.yummy.naraka.client.init.HudRendererRegistry;
import com.yummy.naraka.neoforge.NarakaEventBus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;

import java.util.function.Supplier;


public final class NeoForgeHudRendererRegistry implements HudRendererRegistry.Registrar, NarakaEventBus {
    @Override
    public void registerPreLayer(Identifier id, Supplier<HudRenderer> factory) {
        NARAKA_BUS.addListener(RegisterGuiLayersEvent.class, event -> {
            event.registerBelowAll(id, wrap(factory));
        });
    }

    @Override
    public void registerPostLayer(Identifier id, Supplier<HudRenderer> factory) {
        NARAKA_BUS.addListener(RegisterGuiLayersEvent.class, event -> {
            event.registerAboveAll(id, wrap(factory));
        });
    }

    private static GuiLayer wrap(Supplier<HudRenderer> factory) {
        HudRenderer hudRenderer = factory.get();
        return guiGraphics -> {
            DeltaTracker deltaTracker = Minecraft.getInstance().getDeltaTracker();
            hudRenderer.render(guiGraphics, deltaTracker);
        };
    }
}
