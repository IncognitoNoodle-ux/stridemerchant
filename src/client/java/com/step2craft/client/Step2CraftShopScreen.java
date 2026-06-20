package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import com.step2craft.profile.GlobalCreditProfileManager;
import com.step2craft.shop.UnlockDefinition;
import com.step2craft.shop.UnlockRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class Step2CraftShopScreen extends Screen {

    private static final int SHOP_X = 40;
    private static final int SHOP_Y = 40;
    private static final int ROW_HEIGHT = 34;
    private static final int ROW_WIDTH = 300;

    private static final int CLOSE_BUTTON_SIZE = 18;
    private static final int CLOSE_BUTTON_MARGIN = 12;

    private final GlobalCreditProfile profile;
    private List<UnlockDefinition> availableUnlocks;
    private String feedbackMessage = "Click an item to buy it. Items can be bought repeatedly.";

    private int closeButtonX;
    private int closeButtonY;

    public Step2CraftShopScreen(GlobalCreditProfile profile) {
        super(Component.literal("Step2Craft Shop"));
        this.profile = profile;
        refreshAvailableUnlocks();
    }

    private void refreshAvailableUnlocks() {
        this.availableUnlocks = UnlockRegistry.getAvailableFor(profile);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        updateCloseButtonLayout();

        int x = SHOP_X;
        int y = SHOP_Y;

        graphics.text(this.font, Component.literal("Step2Craft Shop"), x, y, 0xFFFFFFFF, false);

        y += 14;
        graphics.text(this.font, Component.literal("Credits: " + profile.getTotalCredits()), x, y, 0xFFFFDD55, false);

        y += 12;
        graphics.text(this.font, Component.literal("Tier: " + profile.getCurrentTier().name()), x, y, 0xFFAAAAAA, false);

        y += 16;
        graphics.text(this.font, Component.literal(feedbackMessage), x, y, 0xFF88CCFF, false);

        y += 22;

        if (availableUnlocks.isEmpty()) {
            graphics.text(this.font, Component.literal("No available shop items."), x, y, 0xFFAAAAAA, false);
            drawCloseButton(graphics, mouseX, mouseY);
            return;
        }

        for (UnlockDefinition unlock : availableUnlocks) {
            boolean affordable = profile.canAfford(unlock.getCost());

            int rowColor = affordable ? 0xFFFFFFFF : 0xFF777777;

            ItemStack iconStack = createIconStack(unlock);
            iconStack.setCount(unlock.getQuantity());

            graphics.item(iconStack, x, y);

            graphics.text(this.font, Component.literal(unlock.getDisplayName()), x + 24, y + 1, rowColor, false);
            graphics.text(this.font, Component.literal("Cost: " + unlock.getCost()), x + 24, y + 11, 0xFFAAAAAA, false);
            graphics.text(this.font, Component.literal("Qty: " + unlock.getQuantity()), x + 100, y + 11, 0xFFAAAAAA, false);

            String statusText = affordable ? "Click to buy" : "Not enough credits";
            graphics.text(this.font, Component.literal(statusText), x + 24, y + 21, rowColor, false);

            y += ROW_HEIGHT;
        }

        drawCloseButton(graphics, mouseX, mouseY);
    }

    private void updateCloseButtonLayout() {
        closeButtonX = this.width - CLOSE_BUTTON_MARGIN - CLOSE_BUTTON_SIZE;
        closeButtonY = CLOSE_BUTTON_MARGIN;
    }

    private void drawCloseButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, closeButtonX, closeButtonY, CLOSE_BUTTON_SIZE, CLOSE_BUTTON_SIZE);
        int color = hovered ? 0xFFFF5555 : 0xFFFFFFFF;

        graphics.text(this.font, Component.literal("[X]"), closeButtonX, closeButtonY, color, false);
    }

    private ItemStack createIconStack(UnlockDefinition unlock) {
        try {
            var id = net.minecraft.resources.Identifier.parse(unlock.getItemId());
            var reference = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id);

            if (reference.isPresent()) {
                return new ItemStack(reference.get().value());
            }
        } catch (Exception ignored) {
        }

        return net.minecraft.world.item.Items.BARRIER.getDefaultInstance();
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();

        updateCloseButtonLayout();

        if (isInside(mouseX, mouseY, closeButtonX, closeButtonY, CLOSE_BUTTON_SIZE, CLOSE_BUTTON_SIZE)) {
            returnToStorefront();
            return true;
        }

        int x = SHOP_X;
        int y = SHOP_Y + 80;

        for (UnlockDefinition unlock : availableUnlocks) {
            boolean insideRow =
                    mouseX >= x &&
                            mouseX <= x + ROW_WIDTH &&
                            mouseY >= y &&
                            mouseY <= y + ROW_HEIGHT;

            if (insideRow) {
                handleBuyAttempt(unlock);
                return true;
            }

            y += ROW_HEIGHT;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == 256) {
            returnToStorefront();
            return true;
        }

        return super.keyPressed(event);
    }

    private void returnToStorefront() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(new Step2CraftShopCounterScreen(profile));
        }
    }

    private void handleBuyAttempt(UnlockDefinition unlock) {
        if (!profile.hasShopCategory(unlock.getCategory())) {
            feedbackMessage = unlock.getDisplayName() + " is not unlocked yet.";
            refreshAvailableUnlocks();
            return;
        }

        if (unlock.isOneTime() && profile.hasUnlock(unlock.getId())) {
            feedbackMessage = unlock.getDisplayName() + " is already owned.";
            refreshAvailableUnlocks();
            return;
        }

        if (!profile.canAfford(unlock.getCost())) {
            feedbackMessage = "Not enough credits for " + unlock.getDisplayName() + ".";
            refreshAvailableUnlocks();
            return;
        }

        if (this.minecraft == null || this.minecraft.player == null) {
            feedbackMessage = "Could not buy " + unlock.getDisplayName() + ".";
            refreshAvailableUnlocks();
            return;
        }

        ItemStack stackToDeliver = createIconStack(unlock);
        stackToDeliver.setCount(unlock.getQuantity());

        if (stackToDeliver.isEmpty() || stackToDeliver.is(net.minecraft.world.item.Items.BARRIER)) {
            feedbackMessage = "Could not find item for " + unlock.getDisplayName() + ".";
            refreshAvailableUnlocks();
            return;
        }

        boolean added = this.minecraft.player.getInventory().add(stackToDeliver.copy());

        if (!added) {
            feedbackMessage = "Inventory full. Make space, then buy " + unlock.getDisplayName() + ".";
            refreshAvailableUnlocks();
            return;
        }

        boolean spent = profile.spendCredits(unlock.getCost());

        if (!spent) {
            feedbackMessage = "Could not spend credits for " + unlock.getDisplayName() + ".";
            refreshAvailableUnlocks();
            return;
        }

        if (unlock.isOneTime()) {
            profile.addUnlock(unlock.getId());
        }

        GlobalCreditProfileManager.saveProfile();

        feedbackMessage = "Bought " + unlock.getQuantity() + "x " + unlock.getDisplayName() + "!";
        refreshAvailableUnlocks();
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