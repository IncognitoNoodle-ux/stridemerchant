package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import com.step2craft.profile.GlobalCreditProfileManager;
import com.step2craft.profile.MilestoneTier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class Step2CraftPlayerDashboardScreen extends Screen {

    private static final int X = 40;
    private static final int Y = 40;

    private static final int BUTTON_WIDTH = 90;
    private static final int BUTTON_HEIGHT = 18;
    private static final int BUTTON_GAP = 6;

    private static final long MAX_STEP_ENTRY = 999_999;

    private final GlobalCreditProfile profile;
    private long stepEntry;

    public Step2CraftPlayerDashboardScreen(GlobalCreditProfile profile) {
        super(Component.literal("Step2Craft Player Dashboard"));
        this.profile = profile;
        this.stepEntry = 0;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int y = Y;

        graphics.text(this.font, Component.literal("Step2Craft Player Dashboard"), X, y, 0xFFFFFFFF, false);
        y += 24;

        graphics.text(this.font, Component.literal("Lifetime Steps: " + profile.getLifetimeSteps()), X, y, 0xFFFFFFFF, false);
        y += 12;

        graphics.text(this.font, Component.literal("Credits: " + profile.getTotalCredits()), X, y, 0xFFFFFFFF, false);
        y += 12;

        graphics.text(this.font, Component.literal("Current Tier: " + profile.getCurrentTier()), X, y, 0xFFFFFFFF, false);
        y += 12;

        MilestoneTier nextTier = getNextTier(profile.getCurrentTier());

        if (nextTier != null) {
            long remaining = Math.max(0, nextTier.getRequiredSteps() - profile.getLifetimeSteps());

            graphics.text(this.font, Component.literal("Next Tier: " + nextTier), X, y, 0xFFFFFFFF, false);
            y += 12;

            graphics.text(this.font, Component.literal("Steps Remaining: " + remaining), X, y, 0xFFFFFFFF, false);
            y += 18;
        } else {
            graphics.text(this.font, Component.literal("Next Tier: MAX"), X, y, 0xFFFFFFFF, false);
            y += 18;
        }

        graphics.text(this.font, Component.literal("Step Entry: " + formatStepEntry()), X, y, 0xFFFFFF55, false);
        y += 24;

        drawEntryRow(graphics, y, 100_000);
        y += 22;

        drawEntryRow(graphics, y, 10_000);
        y += 22;

        drawEntryRow(graphics, y, 1_000);
        y += 22;

        drawEntryRow(graphics, y, 100);
        y += 22;

        drawEntryRow(graphics, y, 10);
        y += 22;

        drawEntryRow(graphics, y, 1);
        y += 28;

        graphics.text(this.font, Component.literal("[ Add Steps ]"), X, y, 0xFF55FF55, false);
        graphics.text(this.font, Component.literal("[ Open Shop ]"), X + 120, y, 0xFF55AAFF, false);
    }

    private void drawEntryRow(GuiGraphicsExtractor graphics, int y, long amount) {
        graphics.text(this.font, Component.literal("-" + amount), X, y, 0xFFFFAAAA, false);
        graphics.text(this.font, Component.literal("+" + amount), X + 120, y, 0xFFAAFFAA, false);
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();

        int y = Y + 24 + 12 + 12 + 12;

        MilestoneTier nextTier = getNextTier(profile.getCurrentTier());

        if (nextTier != null) {
            y += 12;
            y += 12;
            y += 18;
        } else {
            y += 18;
        }

        y += 24;

        long[] amounts = {100_000, 10_000, 1_000, 100, 10, 1};

        for (long amount : amounts) {
            if (isInside(mouseX, mouseY, X, y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                decreaseStepEntry(amount);
                return true;
            }

            if (isInside(mouseX, mouseY, X + 120, y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                increaseStepEntry(amount);
                return true;
            }

            y += 22;
        }

        y += 6;

        if (isInside(mouseX, mouseY, X, y, 100, BUTTON_HEIGHT)) {
            if (stepEntry > 0) {
                profile.addSteps(stepEntry);
                GlobalCreditProfileManager.saveProfile();
                stepEntry = 0;
            }

            return true;
        }

        if (isInside(mouseX, mouseY, X + 120, y, 100, BUTTON_HEIGHT)) {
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