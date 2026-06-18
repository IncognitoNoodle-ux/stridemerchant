package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class Step2CraftShopCounterScreen extends Screen {

    private static final int PANEL_WIDTH = 260;
    private static final int PANEL_HEIGHT = 210;

    private static final int BUTTON_WIDTH = 110;
    private static final int BUTTON_HEIGHT = 24;

    private final GlobalCreditProfile profile;

    private int panelX;
    private int panelY;

    private int bookX;
    private int bookY;

    private int librarianX;
    private int librarianY;

    public Step2CraftShopCounterScreen(GlobalCreditProfile profile) {
        super(Component.literal("Step2Craft Shop Counter"));
        this.profile = profile;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        updateLayout();

        int centerX = this.width / 2;
        int y = panelY;

        graphics.text(this.font, Component.literal("STEP2CRAFT SHOP"), centerX - 55, y, 0xFFFFFFFF, false);
        y += 24;

        graphics.text(
                this.font,
                Component.literal("Tier: " + profile.getCurrentTier() + "        Credits: " + profile.getTotalCredits()),
                panelX,
                y,
                0xFFFFFFFF,
                false
        );

        graphics.text(this.font, Component.literal("[ BOOK ]"), bookX + 28, bookY + 6, 0xFF55AAFF, false);
        graphics.text(this.font, Component.literal("Click to Open Journal"), panelX + 62, bookY + 32, 0xFFAAAAAA, false);

        graphics.text(this.font, Component.literal("[ LIBRARIAN ]"), librarianX + 15, librarianY + 6, 0xFF55FF55, false);
        graphics.text(this.font, Component.literal("Click to Open Shop"), panelX + 72, librarianY + 32, 0xFFAAAAAA, false);
    }

    private void updateLayout() {
        panelX = (this.width - PANEL_WIDTH) / 2;
        panelY = (this.height - PANEL_HEIGHT) / 2;

        panelX = Math.max(10, panelX);
        panelY = Math.max(10, panelY);

        bookX = (this.width - BUTTON_WIDTH) / 2;
        bookY = panelY + 70;

        librarianX = (this.width - BUTTON_WIDTH) / 2;
        librarianY = panelY + 140;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        updateLayout();

        double mouseX = event.x();
        double mouseY = event.y();

        if (isInside(mouseX, mouseY, bookX, bookY, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            this.minecraft.setScreenAndShow(new Step2CraftPlayerDashboardScreen(profile));
            return true;
        }

        if (isInside(mouseX, mouseY, librarianX, librarianY, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            this.minecraft.setScreenAndShow(new Step2CraftShopScreen(profile));
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    private boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x &&
                mouseX <= x + width &&
                mouseY >= y &&
                mouseY <= y + height;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}