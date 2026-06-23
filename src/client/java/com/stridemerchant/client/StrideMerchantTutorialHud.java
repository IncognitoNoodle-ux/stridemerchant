package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.profile.GlobalCreditProfileManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class StrideMerchantTutorialHud implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();

        if (client == null || client.player == null) {
            return;
        }

        GlobalCreditProfile profile = GlobalCreditProfileManager.loadProfile();

        if (profile.isTutorialShown()) {
            return;
        }

        Component message = Component.translatable("tutorial.stridemerchant.open_shop");

        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();

        int textWidth = client.font.width(message);
        int x = (screenWidth - textWidth) / 2;
        int y = screenHeight - 68;

        graphics.text(
                client.font,
                message,
                x,
                y,
                0xFFFFFFFF,
                true
        );
    }
}