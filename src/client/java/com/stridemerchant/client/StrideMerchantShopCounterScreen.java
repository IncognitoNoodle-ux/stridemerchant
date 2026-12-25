package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;

import java.text.NumberFormat;
import java.util.Locale;

public class StrideMerchantShopCounterScreen extends Screen {

    private static final Identifier STOREFRONT_TEXTURE =
            Identifier.parse("stridemerchant:textures/gui/stridemerchant_storefront.png");

    private static final Identifier CLOSE_NORMAL =
            Identifier.parse("stridemerchant:textures/gui/stridemerchant_close_button_normal.png");

    private static final Identifier CLOSE_HOVER =
            Identifier.parse("stridemerchant:textures/gui/stridemerchant_close_button_hover.png");

    private static final Identifier CLOSE_PRESSED =
            Identifier.parse("stridemerchant:textures/gui/stridemerchant_close_button_pressed.png");

    private static final int TEX_W = 1536;
    private static final int TEX_H = 1024;


    private final GlobalCreditProfile profile;

    private int imageX;
    private int imageY;
    private int imageWidth;
    private int imageHeight;

    public StrideMerchantShopCounterScreen(GlobalCreditProfile profile) {
        super(Component.literal("StrideMerchant Storefront"));
        this.profile = profile;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

        updateLayout();
        updateCursor(mouseX, mouseY);

        graphics.blit(
                GuiPipeline.TEXTURED,
                STOREFRONT_TEXTURE,
                imageX,
                imageY,
                0.0F,
                0.0F,
                imageWidth,
                imageHeight,
                TEX_W,
                TEX_H,
                TEX_W,
                TEX_H
        );

        drawPlates(graphics);
        drawText(graphics);
        drawTipText(graphics);
        drawHoverText(graphics, mouseX, mouseY);
        drawCloseButton(graphics, mouseX, mouseY);
    }

    @Override
    protected void init() {
        updateLayout();
        rebuildClickWidgets();
    }

    private void rebuildClickWidgets() {
        // Librarian zone → Open Shop
        {
            int x = imageX + (int) (imageWidth * 0.18F);
            int y = imageY + (int) (imageHeight * 0.28F);
            int w = (int) (imageWidth * 0.17F);
            int h = (int) (imageHeight * 0.34F);
            addWidget(Button.builder(Component.empty(), b -> openShopScreen()).bounds(x, y, w, h).build());
        }
        // Journal zone → Open Journal
        {
            int x = imageX + (int) (imageWidth * 0.71F);
            int y = imageY + (int) (imageHeight * 0.39F);
            int w = (int) (imageWidth * 0.17F);
            int h = (int) (imageHeight * 0.29F);
            addWidget(Button.builder(Component.empty(), b -> openJournalScreen()).bounds(x, y, w, h).build());
        }
        // Close button zone → close screen
        {
            int size = 22;
            int x = imageX + imageWidth - size - 1;
            int y = imageY + 3;
            addWidget(Button.builder(Component.empty(), b -> onClose()).bounds(x, y, size, size).build());
        }
    }

    @Override
    public void removed() {
        resetCursor();
        super.removed();
    }

    private void openShopScreen() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(new StrideMerchantShopScreen(profile));
        }
    }

    private void openJournalScreen() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(new StrideMerchantPlayerDashboardScreen(profile));
        }
    }

    private void updateCursor(double mouseX, double mouseY) {
        if (isOverLibrarian(mouseX, mouseY) ||
                isOverJournal(mouseX, mouseY) ||
                isOverCloseButton(mouseX, mouseY)) {
            setHandCursor();
        } else {
            resetCursor();
        }
    }

    private void setHandCursor() {
        try {
            CursorTypes.POINTING_HAND.select();
        } catch (Exception ignored) {
        }
    }

    private void resetCursor() {
        try {
            CursorType.DEFAULT.select();
        } catch (Exception ignored) {
        }
    }

    private void drawTipText(GuiGraphicsExtractor graphics) {
        Component tipText = Component.translatable("gui.stridemerchant.storefront.tip");

        int x = imageX + (int) (imageWidth * 0.06F);
        int y = imageY + (int) (imageHeight * 0.90F);

        graphics.text(
                this.font,
                tipText,
                x,
                y,
                0xFFE6C56A,
                true
        );
    }

    private void drawHoverText(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Component hoverText = null;

        if (isOverLibrarian(mouseX, mouseY)) {
            hoverText = Component.translatable("gui.stridemerchant.storefront.open_shop");
        } else if (isOverJournal(mouseX, mouseY)) {
            hoverText = Component.translatable("gui.stridemerchant.storefront.open_journal");
        }

        if (hoverText == null) {
            return;
        }

        int textWidth = this.font.width(hoverText);
        int x = mouseX + 12;
        int y = mouseY + 12;

        if (x + textWidth > this.width - 8) {
            x = mouseX - textWidth - 12;
        }

        if (y + 10 > this.height - 8) {
            y = mouseY - 12;
        }

        graphics.text(
                this.font,
                hoverText,
                x,
                y,
                0xFFFFFFFF,
                true
        );
    }

    private void drawCloseButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int size = 22;

        int x = imageX + imageWidth - size - 1;
        int y = imageY + 3;

        boolean hovered = isOverCloseButton(mouseX, mouseY);

        Identifier texture = CLOSE_NORMAL;

        if (hovered) {
            texture = CLOSE_HOVER;
        }

        graphics.blit(
                GuiPipeline.TEXTURED,
                texture,
                x,
                y,
                0,
                0,
                size,
                size,
                size,
                size,
                size,
                size
        );
    }

    private boolean isOverCloseButton(double mouseX, double mouseY) {
        int size = 22;

        int x = imageX + imageWidth - size - 1;
        int y = imageY + 3;

        return mouseX >= x && mouseX <= x + size &&
                mouseY >= y && mouseY <= y + size;
    }

    private boolean isOverLibrarian(double mouseX, double mouseY) {
        int x = imageX + (int) (imageWidth * 0.18F);
        int y = imageY + (int) (imageHeight * 0.28F);
        int width = (int) (imageWidth * 0.17F);
        int height = (int) (imageHeight * 0.34F);

        return isInside(mouseX, mouseY, x, y, width, height);
    }

    private boolean isOverJournal(double mouseX, double mouseY) {
        int x = imageX + (int) (imageWidth * 0.71F);
        int y = imageY + (int) (imageHeight * 0.39F);
        int width = (int) (imageWidth * 0.17F);
        int height = (int) (imageHeight * 0.29F);

        return isInside(mouseX, mouseY, x, y, width, height);
    }

    private boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x &&
                mouseX <= x + width &&
                mouseY >= y &&
                mouseY <= y + height;
    }

    private void drawPlates(GuiGraphicsExtractor graphics) {
        int plaqueWidth = (int) (imageWidth * 0.24F);
        int plaqueHeight = (int) (imageHeight * 0.24F);

        int leftX = imageX + (int) (imageWidth * 0.06F);
        int rightX = imageX + imageWidth - plaqueWidth - (int) (imageWidth * 0.06F);

        int y = imageY + (int) (imageHeight * 0.02F);

        graphics.blit(
                GuiPipeline.TEXTURED,
                Identifier.parse("stridemerchant:textures/gui/stridemerchant_status_plaque.png"),
                leftX,
                y,
                0,
                0,
                plaqueWidth,
                plaqueHeight,
                1,
                1,
                1,
                1
        );

        graphics.blit(
                GuiPipeline.TEXTURED,
                Identifier.parse("stridemerchant:textures/gui/stridemerchant_status_plaque.png"),
                rightX,
                y,
                0,
                0,
                plaqueWidth,
                plaqueHeight,
                1,
                1,
                1,
                1
        );
    }

    private void drawText(GuiGraphicsExtractor graphics) {
        int plaqueWidth = (int) (imageWidth * 0.24F);
        int plaqueHeight = (int) (imageHeight * 0.24F);

        int leftX = imageX + (int) (imageWidth * 0.06F);
        int rightX = imageX + imageWidth - plaqueWidth - (int) (imageWidth * 0.06F);

        int y = imageY + (int) (imageHeight * 0.02F);

        int headerY = y + (int) (plaqueHeight * 0.22F);
        int textY = y + (int) (plaqueHeight * 0.50F) - 6;

        String tierText = profile.getCurrentTier().name();
        String creditText = NumberFormat.getInstance(Locale.US)
                .format(profile.getTotalCredits()) + " CR";

        graphics.text(
                this.font,
                Component.literal("Store Tier"),
                leftX + (plaqueWidth / 2) - (this.font.width("Store Tier") / 2),
                headerY,
                0xFFE6C56A,
                false
        );

        graphics.text(
                this.font,
                Component.literal(tierText),
                leftX + (plaqueWidth / 2) - (this.font.width(tierText) / 2),
                textY,
                0xFF3B2A1A,
                false
        );

        graphics.text(
                this.font,
                Component.literal("Available Credits"),
                rightX + (plaqueWidth / 2) - (this.font.width("Available Credits") / 2),
                headerY,
                0xFFE6C56A,
                false
        );

        graphics.text(
                this.font,
                Component.literal(creditText),
                rightX + (plaqueWidth / 2) - (this.font.width(creditText) / 2),
                textY,
                0xFF3B2A1A,
                false
        );
    }

    private void updateLayout() {
        float textureAspect = TEX_W / (float) TEX_H;
        float screenAspect = this.width / (float) this.height;

        if (screenAspect > textureAspect) {
            imageHeight = (int) (this.height * 0.90F);
            imageWidth = (int) (imageHeight * textureAspect);
        } else {
            imageWidth = (int) (this.width * 0.90F);
            imageHeight = (int) (imageWidth / textureAspect);
        }

        imageX = (this.width - imageWidth) / 2;
        imageY = (this.height - imageHeight) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}