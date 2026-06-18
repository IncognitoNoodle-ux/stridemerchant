package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import com.step2craft.profile.GlobalCreditProfileManager;
import com.step2craft.profile.MilestoneTier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class Step2CraftPlayerDashboardScreen extends Screen {

    private static final Identifier BOOK_TEXTURE =
            Identifier.parse("step2craft:textures/gui/step2craft_book.png");

    private static final int BOOK_TEXTURE_WIDTH = 512;
    private static final int BOOK_TEXTURE_HEIGHT = 512;

    private static final long MAX_STEP_ENTRY = 999_999;

    private static final long OPEN_ANIMATION_DURATION_MS = 300L;

    private final GlobalCreditProfile profile;
    private long stepEntry;
    private long lastAddedSteps;

    private long animationStartTime;

    private int bookX;
    private int bookY;
    private int bookWidth;
    private int bookHeight;

    private int leftPageX;
    private int rightPageX;
    private int pageY;
    private int pageWidth;

    private float textScale;

    private int rowGap;
    private int statGap;
    private int titleGap;

    private int buttonTextWidth;
    private int buttonClickWidth;
    private int buttonHeight;

    private int minusTextX;
    private int plusTextX;
    private int minusClickX;
    private int plusClickX;

    private int firstEntryRowY;
    private int addStepsButtonY;
    private int undoButtonY;

    public Step2CraftPlayerDashboardScreen(GlobalCreditProfile profile) {
        super(Component.literal("Step2Craft Journal"));
        this.profile = profile;
        this.stepEntry = 0;
        this.lastAddedSteps = 0;
        this.animationStartTime = System.currentTimeMillis();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        updateLayout();

        float progress = getOpenAnimationProgress();
        float animationScale = 0.90F + (0.10F * progress);

        int animatedBookWidth = (int) (bookWidth * animationScale);
        int animatedBookHeight = (int) (bookHeight * animationScale);
        int animatedBookX = bookX + (bookWidth - animatedBookWidth) / 2;
        int animatedBookY = bookY + (bookHeight - animatedBookHeight) / 2;

        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BOOK_TEXTURE,
                animatedBookX,
                animatedBookY,
                0.0F,
                0.0F,
                animatedBookWidth,
                animatedBookHeight,
                BOOK_TEXTURE_WIDTH,
                BOOK_TEXTURE_HEIGHT,
                BOOK_TEXTURE_WIDTH,
                BOOK_TEXTURE_HEIGHT
        );

        if (progress > 0.15F) {
            drawLeftPage(graphics);
            drawRightPage(graphics);
        }
    }

    private float getOpenAnimationProgress() {
        long elapsed = System.currentTimeMillis() - animationStartTime;
        return Math.min(1.0F, elapsed / (float) OPEN_ANIMATION_DURATION_MS);
    }

    private void drawLeftPage(GuiGraphicsExtractor graphics) {
        int x = leftPageX;
        int y = pageY;

        drawCenteredText(graphics, "Step2Craft Journal", x + pageWidth / 2, y, 0xFF1A1208);
        y += titleGap;

        drawStatLine(graphics, "Lifetime Steps:", String.valueOf(profile.getLifetimeSteps()), x, y, 0xFF123A8A);
        y += statGap;

        drawStatLine(graphics, "Credits:", String.valueOf(profile.getTotalCredits()), x, y, 0xFF9A7800);
        y += statGap;

        drawStatLine(graphics, "Current Tier:", String.valueOf(profile.getCurrentTier()), x, y, 0xFF5A3FA3);
        y += statGap;

        MilestoneTier nextTier = getNextTier(profile.getCurrentTier());

        if (nextTier != null) {
            long remaining = Math.max(0, nextTier.getRequiredSteps() - profile.getLifetimeSteps());

            drawStatLine(graphics, "Next Tier:", String.valueOf(nextTier), x, y, 0xFF5A3FA3);
            y += statGap;

            drawStatLine(graphics, "Steps Remaining:", String.valueOf(remaining), x, y, 0xFF087A19);
        } else {
            drawStatLine(graphics, "Next Tier:", "MAX", x, y, 0xFF5A3FA3);
            y += statGap;

            drawStatLine(graphics, "Steps Remaining:", "0", x, y, 0xFF087A19);
        }
    }

    private void drawRightPage(GuiGraphicsExtractor graphics) {
        int x = rightPageX;
        int y = pageY;

        drawCenteredText(graphics, "Step Entry: " + formatStepEntry(), x + pageWidth / 2, y, 0xFF2A1A0A);
        y += titleGap;

        firstEntryRowY = y;

        drawEntryRow(graphics, y, 100_000);
        y += rowGap;

        drawEntryRow(graphics, y, 10_000);
        y += rowGap;

        drawEntryRow(graphics, y, 1_000);
        y += rowGap;

        drawEntryRow(graphics, y, 100);
        y += rowGap;

        drawEntryRow(graphics, y, 10);
        y += rowGap;

        drawEntryRow(graphics, y, 1);
        y += rowGap + (int) (8 * textScale);

        addStepsButtonY = y;
        drawCenteredText(graphics, "[ Add Steps ]", x + pageWidth / 2, y, 0xFF087A19);
        y += rowGap + (int) (4 * textScale);

        drawCenteredText(graphics, "Last Added: " + lastAddedSteps, x + pageWidth / 2, y, 0xFF2A1A0A);
        y += rowGap + (int) (2 * textScale);

        undoButtonY = y;
        drawCenteredText(graphics, "[ Undo Last Entry ]", x + pageWidth / 2, y, 0xFFB05A00);
    }

    private void drawStatLine(GuiGraphicsExtractor graphics, String label, String value, int x, int y, int valueColor) {
        int labelX = x - 10;
        int valueX = x + pageWidth - 30;

        drawText(graphics, label, labelX, y, 0xFF1A1208);
        drawText(graphics, value, valueX, y, valueColor);
    }

    private void drawEntryRow(GuiGraphicsExtractor graphics, int y, long amount) {
        drawCenteredText(graphics, "[ -" + amount + " ]", minusTextX + buttonTextWidth / 2, y, 0xFF7A1010);
        drawCenteredText(graphics, "[ +" + amount + " ]", plusTextX + buttonTextWidth / 2, y, 0xFF087A19);
    }

    private void drawCenteredText(GuiGraphicsExtractor graphics, String text, int centerX, int y, int color) {
        int scaledWidth = (int) (this.font.width(text) * textScale);
        drawText(graphics, text, centerX - scaledWidth / 2, y, color);
    }

    private void drawText(GuiGraphicsExtractor graphics, String text, int x, int y, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(textScale, textScale);
        graphics.text(this.font, Component.literal(text), 0, 0, color, false);
        graphics.pose().popMatrix();
    }

    private void updateLayout() {
        int heightBasedSize = (int) ((this.height - 24) * 0.72F);
        int widthBasedSize = (int) ((this.width - 24) / 1.333F);

        bookHeight = Math.min(heightBasedSize, widthBasedSize);
        bookHeight = Math.min(bookHeight, 387);
        bookHeight = Math.max(bookHeight, 220);

        bookWidth = (int) (bookHeight * 1.333F);

        bookX = (this.width - bookWidth) / 2;
        bookY = (this.height - bookHeight) / 2;

        pageWidth = (int) (bookWidth * 0.30F);

        leftPageX = bookX + (int) (bookWidth * 0.12F);
        rightPageX = bookX + (int) (bookWidth * 0.55F);
        pageY = bookY + (int) (bookHeight * 0.10F);

        textScale = bookHeight / 387.0F;
        textScale = Math.max(0.72F, Math.min(1.0F, textScale));

        rowGap = Math.max((int) (24 * textScale), 16);
        statGap = Math.max((int) (28 * textScale), 18);
        titleGap = Math.max((int) (32 * textScale), 22);

        buttonTextWidth = Math.max((int) (82 * textScale), 58);
        buttonClickWidth = Math.max((int) (58 * textScale), 42);
        buttonHeight = Math.max((int) (18 * textScale), 14);

        int plusColumnOffset = (int) (30 * textScale);

        minusTextX = rightPageX + (int) (4 * textScale);
        plusTextX = rightPageX + pageWidth - buttonTextWidth - (int) (4 * textScale) + plusColumnOffset;

        minusClickX = minusTextX;
        plusClickX = plusTextX + (int) (12 * textScale);
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        updateLayout();

        double mouseX = event.x();
        double mouseY = event.y();

        int y = firstEntryRowY;

        long[] amounts = {100_000, 10_000, 1_000, 100, 10, 1};

        for (long amount : amounts) {
            if (isInside(mouseX, mouseY, minusClickX, y, buttonClickWidth, buttonHeight)) {
                decreaseStepEntry(amount);
                return true;
            }

            if (isInside(mouseX, mouseY, plusClickX, y, buttonClickWidth, buttonHeight)) {
                increaseStepEntry(amount);
                return true;
            }

            y += rowGap;
        }

        int addClickWidth = Math.max((int) (pageWidth * 0.45F), 60);
        int addClickX = rightPageX + pageWidth / 2 - addClickWidth / 2;

        if (isInside(mouseX, mouseY, addClickX, addStepsButtonY, addClickWidth, buttonHeight)) {
            if (stepEntry > 0) {
                lastAddedSteps = stepEntry;
                profile.addSteps(stepEntry);
                GlobalCreditProfileManager.saveProfile();
                stepEntry = 0;
            }

            return true;
        }

        int undoClickWidth = Math.max((int) (pageWidth * 0.70F), 80);
        int undoClickX = rightPageX + pageWidth / 2 - undoClickWidth / 2;

        if (isInside(mouseX, mouseY, undoClickX, undoButtonY, undoClickWidth, buttonHeight)) {
            if (lastAddedSteps > 0) {
                profile.undoSteps(lastAddedSteps);
                GlobalCreditProfileManager.saveProfile();
                lastAddedSteps = 0;
            }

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

    private void increaseStepEntry(long amount) {
        stepEntry = Math.min(MAX_STEP_ENTRY, stepEntry + amount);
    }

    private void decreaseStepEntry(long amount) {
        stepEntry = Math.max(0, stepEntry - amount);
    }

    private String formatStepEntry() {
        return String.format("%06d", stepEntry);
    }

    private MilestoneTier getNextTier(MilestoneTier currentTier) {
        MilestoneTier[] tiers = MilestoneTier.values();

        for (MilestoneTier tier : tiers) {
            if (tier.ordinal() > currentTier.ordinal()) {
                return tier;
            }
        }

        return null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}