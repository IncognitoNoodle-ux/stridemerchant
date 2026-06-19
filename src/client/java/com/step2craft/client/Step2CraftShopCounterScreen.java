package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.text.NumberFormat;
import java.util.Locale;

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

    public Step2CraftShopCounterScreen(GlobalCreditProfile profile) {
        super(Component.literal("Step2Craft Storefront"));
        this.profile = profile;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        updateLayout();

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

        drawPlates(graphics);
        drawPlaqueText(graphics);
    }

    private void drawPlates(GuiGraphicsExtractor graphics) {

        int plaqueWidth = (int) (imageWidth * 0.24F);
        int plaqueHeight = (int) (imageHeight * 0.24F);

        int leftX = imageX + (int) (imageWidth * 0.06F);
        int rightX = imageX + imageWidth - plaqueWidth - (int) (imageWidth * 0.06F);

        int y = imageY + (int) (imageHeight * 0.02F);

        graphics.blit(RenderPipelines.GUI_TEXTURED, PLAQUE_TEXTURE,
                leftX, y, 0.0F, 0.0F,
                plaqueWidth, plaqueHeight,
                1, 1, 1, 1);

        graphics.blit(RenderPipelines.GUI_TEXTURED, PLAQUE_TEXTURE,
                rightX, y, 0.0F, 0.0F,
                plaqueWidth, plaqueHeight,
                1, 1, 1, 1);
    }

    private void drawPlaqueText(GuiGraphicsExtractor graphics) {

        int plaqueWidth = (int) (imageWidth * 0.24F);
        int plaqueHeight = (int) (imageHeight * 0.24F);

        int leftX = imageX + (int) (imageWidth * 0.06F);
        int rightX = imageX + imageWidth - plaqueWidth - (int) (imageWidth * 0.06F);

        int y = imageY + (int) (imageHeight * 0.02F);
        int centerY = y + (plaqueHeight / 2) - 6;

        int headerY = imageY + (int)(imageHeight * 0.08F);

        // HEADERS (RESTORED STABLE)
        graphics.text(this.font,
                Component.literal("Store Tier"),
                leftX + (plaqueWidth / 2) - (this.font.width("Store Tier") / 2),
                headerY,
                0xFFE6C56A,
                false);

        graphics.text(this.font,
                Component.literal("Available Credits"),
                rightX + (plaqueWidth / 2) - (this.font.width("Available Credits") / 2),
                headerY,
                0xFFE6C56A,
                false);

        // TIER (NO JEWEL YET)
        String rawTier = profile.getCurrentTier().name();
        String tierText = formatTierName(rawTier);

        int tierX = leftX + (plaqueWidth / 2) - (this.font.width(tierText) / 2);

        graphics.text(this.font,
                Component.literal(tierText),
                tierX,
                centerY,
                0xFF3B2A1A,
                false);

        // CREDITS (RESTORED)
        String creditText = formatCredits(profile.getTotalCredits());

        int creditsX = rightX + (plaqueWidth / 2) - (this.font.width(creditText) / 2);

        graphics.text(this.font,
                Component.literal(creditText),
                creditsX,
                centerY,
                0xFF3B2A1A,
                false);
    }

    private String formatTierName(String raw) {
        String clean = raw.toLowerCase(Locale.ROOT);
        String cap = Character.toUpperCase(clean.charAt(0)) + clean.substring(1);
        return cap + " Tier";
    }

    private String formatCredits(long credits) {
        return NumberFormat.getInstance(Locale.US).format(credits) + " CR";
    }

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
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}