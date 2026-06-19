package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class Step2CraftShopCounterScreen extends Screen {

    private static final Identifier STOREFRONT_TEXTURE =
            Identifier.parse("step2craft:textures/gui/step2craft_storefront.png");

    private static final Identifier PLAQUE_TEXTURE =
            Identifier.parse("step2craft:textures/gui/step2craft_status_plaque.png");

    private static final int STOREFRONT_TEXTURE_WIDTH = 1536;
    private static final int STOREFRONT_TEXTURE_HEIGHT = 1024;

    private final GlobalCreditProfile profile;

    private int imageX;
    private int imageY;
    private int imageWidth;
    private int imageHeight;

    private int librarianX;
    private int librarianY;
    private int librarianWidth;
    private int librarianHeight;

    private int bookX;
    private int bookY;
    private int bookWidth;
    private int bookHeight;

    public Step2CraftShopCounterScreen(GlobalCreditProfile profile) {
        super(Component.literal("Step2Craft Storefront"));
        this.profile = profile;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        updateLayout();

        // =========================
        // BACKGROUND STOREFRONT
        // =========================
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                STOREFRONT_TEXTURE,
                imageX,
                imageY,
                0.0F,
                0.0F,
                imageWidth,
                imageHeight,
                STOREFRONT_TEXTURE_WIDTH,
                STOREFRONT_TEXTURE_HEIGHT,
                STOREFRONT_TEXTURE_WIDTH,
                STOREFRONT_TEXTURE_HEIGHT
        );

        // =========================
        // PLAQUES
        // =========================
        drawPlates(graphics);
        drawPlaqueText(graphics);
    }

    // =========================================================
    // PLAQUE BACKGROUND RENDERING
    // =========================================================
    private void drawPlates(GuiGraphicsExtractor graphics) {

        int plaqueWidth = (int) (imageWidth * 0.24F);
        int plaqueHeight = (int) (imageHeight * 0.24F);

        int leftX = imageX + (int) (imageWidth * 0.06F);
        int rightX = imageX + imageWidth - plaqueWidth - (int) (imageWidth * 0.06F);

        int y = imageY + (int) (imageHeight * 0.02F);

        // LEFT PLAQUE (Tier)
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                PLAQUE_TEXTURE,
                leftX,
                y,
                0.0F,
                0.0F,
                plaqueWidth,
                plaqueHeight,
                1,
                1,
                1,
                1
        );

        // RIGHT PLAQUE (Credits)
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                PLAQUE_TEXTURE,
                rightX,
                y,
                0.0F,
                0.0F,
                plaqueWidth,
                plaqueHeight,
                1,
                1,
                1,
                1
        );
    }

    // =========================================================
    // PLAQUE TEXT OVERLAY
    // =========================================================
    private void drawPlaqueText(GuiGraphicsExtractor graphics) {

        int plaqueWidth = (int) (imageWidth * 0.24F);
        int plaqueHeight = (int) (imageHeight * 0.24F);

        int leftX = imageX + (int) (imageWidth * 0.06F);
        int rightX = imageX + imageWidth - plaqueWidth - (int) (imageWidth * 0.06F);

        int y = imageY + (int) (imageHeight * 0.02F);
        int centerY = y + (plaqueHeight / 2) - 4;

        int tierColor = 0xFF3B2A1A;
        int creditColor = 0xFF3B2A1A;

        int headerColor = 0xFFE6C56A;
        int headerY = imageY + (int)(imageHeight * 0.035F) + (int)(imageHeight * 0.045F);

        graphics.text(
                this.font,
                Component.literal("Store Tier"),
                leftX + (plaqueWidth / 2) - (this.font.width("Store Tier") / 2),
                headerY,
                headerColor,
                false
        );

        graphics.text(
                this.font,
                Component.literal("Available Credit"),
                rightX + (plaqueWidth / 2) - (this.font.width("Available Credit") / 2),
                headerY,
                headerColor,
                false
        );

        // LEFT → TIER
        String tier = profile.getCurrentTier().name();
        int tierWidth = this.font.width(tier);

        int tierX = leftX + (plaqueWidth / 2) - (tierWidth / 2);

        graphics.text(
                this.font,
                Component.literal(tier),
                tierX,
                centerY,
                tierColor,
                false
        );

        // RIGHT → CREDITS
        String credits = String.valueOf(profile.getTotalCredits());
        int creditsWidth = this.font.width(credits);

        int creditsX = rightX + (plaqueWidth / 2) - (creditsWidth / 2);

        graphics.text(
                this.font,
                Component.literal(credits),
                creditsX,
                centerY,
                creditColor,
                false
        );
    }

    // =========================================================
    // LAYOUT
    // =========================================================
    private void updateLayout() {

        float textureAspect = STOREFRONT_TEXTURE_WIDTH / (float) STOREFRONT_TEXTURE_HEIGHT;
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

        int oldLibrarianX = imageX + (int) (imageWidth * 0.08F);
        int oldLibrarianY = imageY + (int) (imageHeight * 0.34F);
        int oldLibrarianWidth = (int) (imageWidth * 0.28F);
        int oldLibrarianHeight = (int) (imageHeight * 0.42F);

        librarianX = oldLibrarianX + oldLibrarianWidth / 2 - (int) (imageWidth * 0.045F);
        librarianY = oldLibrarianY;
        librarianWidth = oldLibrarianWidth / 2;
        librarianHeight = oldLibrarianHeight / 2;

        int oldBookX = imageX + (int) (imageWidth * 0.63F);
        int oldBookY = imageY + (int) (imageHeight * 0.38F);
        int oldBookWidth = (int) (imageWidth * 0.27F);
        int oldBookHeight = (int) (imageHeight * 0.34F);

        bookX = oldBookX + oldBookWidth / 2 - (int) (imageWidth * 0.030F);
        bookY = oldBookY + (int) (imageHeight * 0.020F);
        bookWidth = oldBookWidth / 2;
        bookHeight = oldBookHeight / 2;
    }

    // =========================================================
    // INPUT (unchanged)
    // =========================================================
    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        updateLayout();

        double mouseX = event.x();
        double mouseY = event.y();

        if (isInside(mouseX, mouseY, bookX, bookY, bookWidth, bookHeight)) {
            this.minecraft.setScreenAndShow(new Step2CraftPlayerDashboardScreen(profile));
            return true;
        }

        if (isInside(mouseX, mouseY, librarianX, librarianY, librarianWidth, librarianHeight)) {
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