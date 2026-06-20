package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import com.step2craft.profile.GlobalCreditProfileManager;
import com.step2craft.shop.UnlockDefinition;
import com.step2craft.shop.UnlockRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class Step2CraftShopScreen extends Screen {

    private static final Identifier TRADE_TEXTURE =
            Identifier.parse("step2craft:textures/gui/step2craft_trade_screen.png");

    private static final int TEX_W = 1658;
    private static final int TEX_H = 949;

    private static final int ROW_HEIGHT = 34;
    private static final int ROW_WIDTH = 620;

    private final GlobalCreditProfile profile;
    private List<UnlockDefinition> availableUnlocks;
    private String feedbackMessage = "Click an item to buy it.";

    private int imageX;
    private int imageY;
    private int imageWidth;
    private int imageHeight;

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

        updateLayout();

        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TRADE_TEXTURE,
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

        drawMerchantIntro(graphics);
        drawStatusText(graphics);
        drawShopList(graphics);
    }

    private void drawMerchantIntro(GuiGraphicsExtractor graphics) {
        int titleX = imageX + (int) (imageWidth * 0.130F);
        int titleY = imageY + (int) (imageHeight * 0.110F);


        graphics.pose().pushMatrix();
        graphics.pose().scale(1.25F);

        graphics.text(
                this.font,
                Component.translatable("gui.step2craft.merchant.title"),
                (int)(titleX / 1.5F),
                (int)(titleY / 1.5F),
                0xFF3B2A1A,
                false
        );

        graphics.pose().popMatrix();

        int descX = imageX + (int) (imageWidth * 0.075F);
        int descY = imageY + (int) (imageHeight * 0.695F);

        graphics.text(this.font, Component.translatable("gui.step2craft.merchant.welcome_1"), descX, descY, 0xFF3B2A1A, false);
        graphics.text(this.font, Component.translatable("gui.step2craft.merchant.welcome_2"), descX, descY + 14, 0xFF3B2A1A, false);

        graphics.text(this.font, Component.translatable("gui.step2craft.merchant.info_1"), descX, descY + 42, 0xFF3B2A1A, false);
        graphics.text(this.font, Component.translatable("gui.step2craft.merchant.info_2"), descX, descY + 56, 0xFF3B2A1A, false);
    }

    private void drawStatusText(GuiGraphicsExtractor graphics) {
        String creditText = NumberFormat.getInstance(Locale.US).format(profile.getTotalCredits());
        String tierText = profile.getCurrentTier().name();

        int creditsX = imageX + (int) (imageWidth * 0.330F);
        int creditsY = imageY + (int) (imageHeight * 0.925F);

        int tierX = imageX + (int) (imageWidth * 0.715F);
        int tierY = imageY + (int) (imageHeight * 0.925F);

        graphics.text(this.font, Component.literal(creditText), creditsX, creditsY, 0xFFFFDD55, false);
        graphics.text(this.font, Component.literal(tierText), tierX, tierY, 0xFFFFFFFF, false);
    }

    private void drawShopList(GuiGraphicsExtractor graphics) {
        int x = getListX();
        int y = getListTopY();

        graphics.text(this.font, Component.literal(feedbackMessage), x, y, 0xFF3B2A1A, false);

        y += 24;

        if (availableUnlocks.isEmpty()) {
            graphics.text(this.font, Component.literal("No available shop items."), x, y, 0xFF3B2A1A, false);
            return;
        }

        int bottomLimit = getListBottomY();

        for (UnlockDefinition unlock : availableUnlocks) {
            if (y + ROW_HEIGHT > bottomLimit) {
                break;
            }

            boolean affordable = profile.canAfford(unlock.getCost());
            int rowColor = affordable ? 0xFF3B2A1A : 0xFF777777;

            ItemStack iconStack = createIconStack(unlock);
            iconStack.setCount(unlock.getQuantity());

            graphics.item(iconStack, x, y);

            graphics.text(this.font, Component.literal(unlock.getDisplayName()), x + 24, y + 1, rowColor, false);
            graphics.text(this.font, Component.literal("x" + unlock.getQuantity()), x + 250, y + 1, rowColor, false);
            graphics.text(this.font, Component.literal(String.valueOf(unlock.getCost())), x + 330, y + 1, rowColor, false);

            y += ROW_HEIGHT;
        }
    }

    private int getListX() {
        return imageX + (int) (imageWidth * 0.365F);
    }

    private int getListTopY() {
        return imageY + (int) (imageHeight * 0.115F);
    }

    private int getListBottomY() {
        return imageY + (int) (imageHeight * 0.860F);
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
        updateLayout();

        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();

        if (isOverCloseButton(mouseX, mouseY)) {
            returnToStorefront();
            return true;
        }

        int x = getListX();
        int y = getListTopY() + 24;
        int bottomLimit = getListBottomY();

        for (UnlockDefinition unlock : availableUnlocks) {
            if (y + ROW_HEIGHT > bottomLimit) {
                break;
            }

            if (isInside(mouseX, mouseY, x, y, ROW_WIDTH, ROW_HEIGHT)) {
                handleBuyAttempt(unlock);
                return true;
            }

            y += ROW_HEIGHT;
        }

        return super.mouseClicked(event, doubleClick);
    }

    private boolean isOverCloseButton(double mouseX, double mouseY) {
        int x = imageX + (int) (imageWidth * 0.925F);
        int y = imageY + (int) (imageHeight * 0.025F);
        int size = (int) (imageWidth * 0.045F);

        return isInside(mouseX, mouseY, x, y, size, size);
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