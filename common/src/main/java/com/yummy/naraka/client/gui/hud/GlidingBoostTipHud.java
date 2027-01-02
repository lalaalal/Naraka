package com.yummy.naraka.client.gui.hud;

import com.yummy.naraka.client.event.ClientEvents;
import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.core.component.NarakaDataComponentTypes;
import com.yummy.naraka.data.lang.LanguageKey;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class GlidingBoostTipHud implements HudRenderer {
    private final Minecraft minecraft;
    private float alpha;

    public GlidingBoostTipHud() {
        this.minecraft = Minecraft.getInstance();
        ClientEvents.TICK_PRE.register(this::tick);
    }

    private void textRightAlign(GuiGraphicsExtractor graphics, Component component, int x, int y, int color) {
        int width = minecraft.font.width(component);
        graphics.text(minecraft.font, component, x - width, y, color);
    }

    private boolean canDisplay(LivingEntity livingEntity) {
        ItemStack itemStack = livingEntity.getItemBySlot(EquipmentSlot.CHEST);
        return livingEntity.isFallFlying() && itemStack.has(NarakaDataComponentTypes.HEROBRINE_SCARF.get())
                && !livingEntity.isSprinting();
    }

    private void tick(Minecraft minecraft) {
        Player player = minecraft.player;
        if (player == null || !NarakaConfig.CLIENT.displayGlidingBoostTip.getValue())
            return;

        if (canDisplay(player)) {
            alpha = Math.min(alpha + 0.05f, 1);
        } else {
            alpha = Math.max(alpha - 0.05f, 0);
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (alpha == 0 || !NarakaConfig.CLIENT.displayGlidingBoostTip.getValue())
            return;

        Component boostTip = Component.translatable(LanguageKey.GLIDING_BOOST_TIP, minecraft.options.keyUp.getTranslatedKeyMessage());
        Component accelerationTip = Component.translatable(LanguageKey.GLIDING_BOOST_ACCELERATION_TIP, minecraft.options.keySprint.getTranslatedKeyMessage());

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        int x = width - 10;
        int y = height - 35;

        int color = ARGB.white(alpha);
        textRightAlign(graphics, accelerationTip, x, y, color);
        y -= (minecraft.font.lineHeight + 5);
        textRightAlign(graphics, boostTip, x, y, color);
    }
}
