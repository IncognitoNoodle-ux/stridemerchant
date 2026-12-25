package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.profile.MilestoneTier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class StrideMerchantPlayerDashboardScreen extends Screen {

    private static final Identifier BOOK_TEXTURE =
            Identifier.parse("stridemerchant:textures/gui/stridemerchant_book.png");

    private static final Identifier STOREFRONT_TEXTURE =
            Identifier.parse("stridemerchant:textures/gui/stridemerchant_storefront.png");

    private static final Identifier ENTRY_FIELD_TEXTURE =
            Identifier.parse("stridemerchant:textures/gui/stridemerchant_entry_field.png");

    private static final int BOOK_TEXTURE_WIDTH = 512;
    private static final int BOOK_TEXTURE_HEIGHT = 512;

    private static final int STOREFRONT_TEXTURE_WIDTH = 1536;
    private static final int STOREFRONT_TEXTURE_HEIGHT = 1024;

    private static final int ENTRY_FIELD_TEXTURE_WIDTH = 1536;
    private static final int ENTRY_FIELD_TEXTURE_HEIGHT = 1024;

    private static final long MAX_STEP_ENTRY = 999_999;
    private static final long OPEN_ANIMATION_DURATION_MS = 300L;

    private final GlobalCreditProfile profile;
    private String stepEntryText;
    private long lastAddedSteps;

    private long animationStartTime;

    private int storefrontX;
    private int storefrontY;
    private int storefrontWidth;
    private int storefrontHeight;

    private int bookX;
    private int bookY;
    private int bookWidth;
    private int bookHeight;

    private int leftPageX;
    private int rightPageX;
    private int pageY;
    private int pageWidth;

    private int closeButtonX;
    private int closeButtonY;
    private int closeButtonWidth;
    private int closeButtonHeight;

    private float textScale;

    private int rowGap;
    private int statGap;
    private int titleGap;

    private int buttonHeight;

    private int inputBoxX;
    private int inputBoxY;
    private int inputBoxWidth;
    private int inputBoxHeight;

    private int addStepsButtonY;
    private int undoButtonY;
    private int resetButtonY;

    private EditBox editBox;
    private boolean resetConfirmationMode;

    public StrideMerchantPlayerDashboardScreen(GlobalCreditProfile profile) {
        super(Component.translatable("gui.stridemerchant.journal.title"));
        this.profile = profile;
        this.stepEntryText = "";
        this.lastAddedSteps = 0;
        this.animationStartTime = System.currentTimeMillis();
        this.resetConfirmationMode = false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

        updateLayout();

        drawStorefrontBackground(graphics);
        drawBackgroundDarkening(graphics);

        float progress = getOpenAnimationProgress();
        float animationScale = 0.90F + (0.10F * progress);

        int animatedBookWidth = (int) (bookWidth * animationScale);
        int animatedBookHeight = (int) (bookHeight * animationScale);
        int animatedBookX = bookX + (bookWidth - animatedBookWidth) / 2;
        int animatedBookY = bookY + (bookHeight - animatedBookHeight) / 2;

        graphics.blit(
                GuiPipeline.TEXTURED,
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
            drawCloseButton(graphics, mouseX, mouseY);
        }
    }

    private void drawStorefrontBackground(GuiGraphicsExtractor graphics) {
        graphics.blit(
                GuiPipeline.TEXTURED,
                STOREFRONT_TEXTURE,
                storefrontX,
                storefrontY,
                0.0F,
                0.0F,
                storefrontWidth,
                storefrontHeight,
                STOREFRONT_TEXTURE_WIDTH,
                STOREFRONT_TEXTURE_HEIGHT,
                STOREFRONT_TEXTURE_WIDTH,
                STOREFRONT_TEXTURE_HEIGHT
        );
    }

    private void drawBackgroundDarkening(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, this.width, this.height, 0x66000000);
    }

    private float getOpenAnimationProgress() {
        long elapsed = System.currentTimeMillis() - animationStartTime;
        return Math.min(1.0F, elapsed / (float) OPEN_ANIMATION_DURATION_MS);
    }

    private void drawLeftPage(GuiGraphicsExtractor graphics) {
        int x = leftPageX;
        int y = pageY;

        drawCenteredText(graphics, Component.translatable("gui.stridemerchant.journal.title"), x + pageWidth / 2, y, 0xFF1A1208);
        y += titleGap;

        drawStatLine(graphics, Component.translatable("gui.stridemerchant.journal.lifetime_steps"), Component.literal(String.valueOf(profile.getLifetimeSteps())), x, y, 0xFF123A8A);
        y += statGap;

        drawStatLine(graphics, Component.translatable("gui.stridemerchant.journal.credits"), Component.literal(String.valueOf(profile.getTotalCredits())), x, y, 0xFF9A7800);
        y += statGap;

        drawStatLine(graphics, Component.translatable("gui.stridemerchant.journal.current_tier"), Component.literal(String.valueOf(profile.getCurrentTier())), x, y, 0xFF5A3FA3);
        y += statGap;

        MilestoneTier nextTier = getNextTier(profile.getCurrentTier());

        if (nextTier != null) {
            long remaining = Math.max(0, nextTier.getRequiredSteps() - profile.getLifetimeSteps());

            drawStatLine(graphics, Component.translatable("gui.stridemerchant.journal.next_tier"), Component.literal(String.valueOf(nextTier)), x, y, 0xFF5A3FA3);
            y += statGap;

            drawStatLine(graphics, Component.translatable("gui.stridemerchant.journal.steps_remaining"), Component.literal(String.valueOf(remaining)), x, y, 0xFF087A19);
        } else {
            drawStatLine(graphics, Component.translatable("gui.stridemerchant.journal.next_tier"), Component.translatable("gui.stridemerchant.journal.max"), x, y, 0xFF5A3FA3);
            y += statGap;

            drawStatLine(graphics, Component.translatable("gui.stridemerchant.journal.steps_remaining"), Component.literal("0"), x, y, 0xFF087A19);
        }
    }

    private void drawRightPage(GuiGraphicsExtractor graphics) {
        int x = rightPageX;
        int y = pageY;

        drawCenteredText(graphics, Component.translatable("gui.stridemerchant.journal.step_entry"), x + pageWidth / 2, y, 0xFF2A1A0A);
        y += titleGap;

        inputBoxY = y;
        drawInputBox(graphics);
        y += inputBoxHeight + (int) (8 * textScale);

        addStepsButtonY = y;
        drawCenteredText(graphics, Component.translatable("gui.stridemerchant.journal.add_steps"), x + pageWidth / 2, y, 0xFF087A19);
        y += rowGap + (int) (4 * textScale);

        drawCenteredText(graphics, Component.translatable("gui.stridemerchant.journal.last_added", lastAddedSteps), x + pageWidth / 2, y, 0xFF2A1A0A);
        y += rowGap + (int) (2 * textScale);

        undoButtonY = y;
        drawCenteredText(graphics, Component.translatable("gui.stridemerchant.journal.undo_last_entry"), x + pageWidth / 2, y, 0xFFB05A00);
        y += rowGap + (int) (8 * textScale);

        if (resetConfirmationMode) {
            drawCenteredText(graphics, Component.translatable("gui.stridemerchant.journal.reset_warning"), x + pageWidth / 2, y, 0xFF8A0000);
            y += rowGap;
        }

        resetButtonY = y;
        Component resetText = resetConfirmationMode
                ? Component.translatable("gui.stridemerchant.journal.confirm_reset")
                : Component.translatable("gui.stridemerchant.journal.reset_profile");

        int resetColor = resetConfirmationMode ? 0xFFB00000 : 0xFF5A1A1A;
        drawCenteredText(graphics, resetText, x + pageWidth / 2, resetButtonY, resetColor);
    }

    private void drawCloseButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, closeButtonX, closeButtonY, closeButtonWidth, closeButtonHeight);
        int color = hovered ? 0xFFB00000 : 0xFF5A1A1A;

        drawText(graphics, Component.literal("[X]"), closeButtonX, closeButtonY, color);
    }

    private void drawInputBox(GuiGraphicsExtractor graphics) {
        graphics.blit(
                GuiPipeline.TEXTURED,
                ENTRY_FIELD_TEXTURE,
                inputBoxX,
                inputBoxY,
                0.0F,
                0.0F,
                inputBoxWidth,
                inputBoxHeight,
                ENTRY_FIELD_TEXTURE_WIDTH,
                ENTRY_FIELD_TEXTURE_HEIGHT,
                ENTRY_FIELD_TEXTURE_WIDTH,
                ENTRY_FIELD_TEXTURE_HEIGHT
        );

        String displayText = stepEntryText;

        if (editBox != null && editBox.isFocused() && (System.currentTimeMillis() / 500L) % 2L == 0L) {
            displayText += "|";
        }

        int textPaddingX = Math.max((int) (14 * textScale), 8);
        int textY = inputBoxY + (inputBoxHeight / 2) - (int) (5 * textScale);

        drawText(graphics, Component.literal(displayText), inputBoxX + textPaddingX, textY, 0xFF2A1A0A);
    }

    private void drawStatLine(GuiGraphicsExtractor graphics, Component label, Component value, int x, int y, int valueColor) {
        int labelX = x - 10;
        int valueX = x + pageWidth - 30;

        drawText(graphics, label, labelX, y, 0xFF1A1208);
        drawText(graphics, value, valueX, y, valueColor);
    }

    private void drawCenteredText(GuiGraphicsExtractor graphics, Component text, int centerX, int y, int color) {
        int scaledWidth = (int) (this.font.width(text) * textScale);
        drawText(graphics, text, centerX - scaledWidth / 2, y, color);
    }

    private void drawText(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(textScale, textScale);
        graphics.text(this.font, text, 0, 0, color, false);
        graphics.pose().popMatrix();
    }

    private void updateLayout() {
        updateStorefrontLayout();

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
        textScale = Math.max(1F, Math.min(1.10F, textScale));

        rowGap = Math.max((int) (24 * textScale), 16);
        statGap = Math.max((int) (28 * textScale), 18);
        titleGap = Math.max((int) (32 * textScale), 22);

        buttonHeight = Math.max((int) (18 * textScale), 14);

        inputBoxWidth = Math.max((int) (pageWidth * 0.82F), 96);
        inputBoxHeight = Math.max((int) (32 * textScale), 48);
        inputBoxX = rightPageX + pageWidth / 2 - inputBoxWidth / 2;

        closeButtonWidth = Math.max((int) (16 * textScale), 12);
        closeButtonHeight = Math.max((int) (16 * textScale), 12);
        closeButtonX = rightPageX + pageWidth - closeButtonWidth + (int) (32 * textScale);
        closeButtonY = pageY - (int) (10 * textScale);
    }

    private void updateStorefrontLayout() {
        float textureAspect = STOREFRONT_TEXTURE_WIDTH / (float) STOREFRONT_TEXTURE_HEIGHT;
        float screenAspect = this.width / (float) this.height;

        if (screenAspect > textureAspect) {
            storefrontHeight = (int) (this.height * 0.90F);
            storefrontWidth = (int) (storefrontHeight * textureAspect);
        } else {
            storefrontWidth = (int) (this.width * 0.90F);
            storefrontHeight = (int) (storefrontWidth / textureAspect);
        }

        storefrontX = (this.width - storefrontWidth) / 2;
        storefrontY = (this.height - storefrontHeight) / 2;
    }

    @Override
    protected void init() {
        updateLayout();
        rebuildClickWidgets();
    }

    private void rebuildClickWidgets() {
        // Mirror drawRightPage Y layout to compute button positions
        int y = pageY + titleGap;
        int computedInputBoxY = y;
        y += inputBoxHeight + (int) (8 * textScale);
        int computedAddStepsY = y;
        y += rowGap + (int) (4 * textScale);
        y += rowGap + (int) (2 * textScale);
        int computedUndoY = y;
        y += rowGap + (int) (8 * textScale);
        if (resetConfirmationMode) y += rowGap;
        int computedResetY = y;

        // Close [X]
        addWidget(Button.builder(Component.empty(), b -> returnToStorefront())
                .bounds(closeButtonX, closeButtonY, closeButtonWidth, closeButtonHeight).build());

        // EditBox handles all keyboard input — invisible, just for event routing
        editBox = new EditBox(this.font, inputBoxX, computedInputBoxY, inputBoxWidth, inputBoxHeight, Component.empty());
        editBox.setMaxLength(18);
        editBox.setValue(stepEntryText);
        editBox.setResponder(text -> {
            if (text.chars().allMatch(Character::isDigit)) {
                stepEntryText = text;
            } else {
                editBox.setValue(stepEntryText);
            }
        });
        addWidget(editBox);

        // Clicking the input area focuses the EditBox
        addWidget(Button.builder(Component.empty(), b -> {
            setFocused(editBox);
            resetConfirmationMode = false;
        }).bounds(inputBoxX, computedInputBoxY, inputBoxWidth, inputBoxHeight).build());

        // Add steps
        int addW = Math.max((int) (pageWidth * 0.45F), 60);
        int addX = rightPageX + pageWidth / 2 - addW / 2;
        addWidget(Button.builder(Component.empty(), b -> {
            long steps = parseStepEntry();
            if (steps > 0) {
                lastAddedSteps = steps;
                profile.addSteps(steps);
                ClientProfileActionSender.sendAddSteps(steps);
            }
            resetConfirmationMode = false;
            stepEntryText = "";
            if (editBox != null) editBox.setValue("");
            setFocused(null);
        }).bounds(addX, computedAddStepsY, addW, buttonHeight).build());

        // Undo
        int undoW = Math.max((int) (pageWidth * 0.70F), 80);
        int undoX = rightPageX + pageWidth / 2 - undoW / 2;
        addWidget(Button.builder(Component.empty(), b -> {
            if (lastAddedSteps > 0) {
                profile.undoSteps(lastAddedSteps);
                ClientProfileActionSender.sendUndoSteps(lastAddedSteps);
                lastAddedSteps = 0;
            }
            resetConfirmationMode = false;
            setFocused(null);
        }).bounds(undoX, computedUndoY, undoW, buttonHeight).build());

        // Reset (Y changes when confirmation mode toggles — rebuild on click)
        int resetW = Math.max((int) (pageWidth * 0.78F), 96);
        int resetX = rightPageX + pageWidth / 2 - resetW / 2;
        addWidget(Button.builder(Component.empty(), b -> {
            if (resetConfirmationMode) {
                profile.resetProgress();
                ClientProfileActionSender.sendResetProfile();
                lastAddedSteps = 0;
                stepEntryText = "";
                if (editBox != null) editBox.setValue("");
                resetConfirmationMode = false;
            } else {
                resetConfirmationMode = true;
            }
            setFocused(null);
            rebuildWidgets();
        }).bounds(resetX, computedResetY, resetW, buttonHeight).build());
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == 256) {
            returnToStorefront();
            return true;
        }

        // Enter / numpad Enter — submit when the input field is focused
        if (editBox != null && editBox.isFocused() && (event.key() == 257 || event.key() == 335)) {
            long parsedSteps = parseStepEntry();

            if (parsedSteps > 0) {
                lastAddedSteps = parsedSteps;
                profile.addSteps(parsedSteps);
                ClientProfileActionSender.sendAddSteps(parsedSteps);
            }

            resetConfirmationMode = false;
            stepEntryText = "";
            editBox.setValue("");
            setFocused(null);
            return true;
        }

        return super.keyPressed(event);
    }

    private void returnToStorefront() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(new StrideMerchantShopCounterScreen(profile));
        }
    }

    private boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x &&
                mouseX <= x + width &&
                mouseY >= y &&
                mouseY <= y + height;
    }

    private long parseStepEntry() {
        return parseStepEntry(stepEntryText);
    }

    private long parseStepEntry(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        try {
            long value = Long.parseLong(text);
            return Math.max(0, Math.min(MAX_STEP_ENTRY, value));
        } catch (NumberFormatException exception) {
            return 0;
        }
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