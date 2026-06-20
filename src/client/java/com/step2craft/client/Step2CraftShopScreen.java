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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Step2CraftShopScreen extends Screen {

    private static final Identifier TRADE_TEXTURE =
            Identifier.parse("step2craft:textures/gui/step2craft_trade_screen.png");

    private static final int TEX_W = 1658;
    private static final int TEX_H = 949;

    private static final int ROW_HEIGHT = 34;

    private final GlobalCreditProfile profile;
    private List<UnlockDefinition> availableUnlocks;
    private String feedbackMessage = "Click an item to buy it.";

    private int imageX;
    private int imageY;
    private int imageWidth;
    private int imageHeight;

    private int scrollOffset = 0;

    private boolean draggingScrollbar = false;
    private int scrollbarDragOffsetY = 0;

    public Step2CraftShopScreen(GlobalCreditProfile profile) {
        super(Component.literal("Step2Craft Shop"));
        this.profile = profile;
        refreshAvailableUnlocks();
    }

    private void refreshAvailableUnlocks() {
        this.availableUnlocks = UnlockRegistry.getAvailableFor(profile);
        clampScrollOffset();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        updateLayout();
        clampScrollOffset();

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
        drawShopList(graphics, mouseX, mouseY);
        drawScrollbar(graphics);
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

    private void drawShopList(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = getListX();
        int y = getListTopY();

        UnlockDefinition hoveredUnlock = null;

        graphics.text(this.font, Component.literal(feedbackMessage), x, y, 0xFF3B2A1A, false);

        y += 24;

        if (availableUnlocks.isEmpty()) {
            graphics.text(this.font, Component.literal("No available shop items."), x, y, 0xFF3B2A1A, false);
            return;
        }

        int bottomLimit = getListBottomY();
        int visibleRows = getVisibleRowCount();

        for (int visibleIndex = 0; visibleIndex < visibleRows; visibleIndex++) {
            int itemIndex = scrollOffset + visibleIndex;

            if (itemIndex >= availableUnlocks.size()) {
                break;
            }

            UnlockDefinition unlock = availableUnlocks.get(itemIndex);

            boolean hovered = isInside(mouseX, mouseY, x, y, getRowHitboxWidth(), ROW_HEIGHT);

            if (hovered) {
                hoveredUnlock = unlock;
                graphics.fill(
                        x - 6,
                        y - 3,
                        getRowHighlightRightX(),
                        y + ROW_HEIGHT - 3,
                        0x40FFD700
                );
            }

            boolean affordable = profile.canAfford(unlock.getCost());
            int rowColor = affordable ? 0xFF3B2A1A : 0xFF777777;

            ItemStack iconStack = createIconStack(unlock);
            iconStack.setCount(unlock.getQuantity());

            graphics.item(iconStack, x, y);

            graphics.text(this.font, Component.literal(unlock.getDisplayName()), x + 24, y + 1, rowColor, false);
            graphics.text(this.font, Component.literal("x" + unlock.getQuantity()), getQuantityColumnX(), y + 1, rowColor, false);
            graphics.text(this.font, Component.literal(String.valueOf(unlock.getCost())), getCostColumnX(), y + 1, rowColor, false);

            y += ROW_HEIGHT;

            if (y + ROW_HEIGHT > bottomLimit && visibleIndex + 1 < visibleRows) {
                break;
            }
        }

        if (hoveredUnlock != null) {
            drawUnlockTooltip(graphics, hoveredUnlock, mouseX, mouseY);
        }
    }

    private void drawScrollbar(GuiGraphicsExtractor graphics) {
        if (!shouldShowScrollbar()) {
            return;
        }

        int trackX = getScrollbarTrackX();
        int trackY = getScrollbarTrackY();
        int trackWidth = getScrollbarTrackWidth();
        int trackHeight = getScrollbarTrackHeight();

        graphics.fill(trackX, trackY, trackX + trackWidth, trackY + trackHeight, 0x703B2A1A);
        graphics.fill(trackX + 1, trackY + 1, trackX + trackWidth - 1, trackY + trackHeight - 1, 0x40F3E0B8);

        int thumbY = getScrollbarThumbY();
        int thumbHeight = getScrollbarThumbHeight(trackHeight);

        graphics.fill(trackX, thumbY, trackX + trackWidth, thumbY + thumbHeight, 0xFF7A4A24);
        graphics.fill(trackX + 1, thumbY + 1, trackX + trackWidth - 1, thumbY + thumbHeight - 1, 0xFFC28A3A);
    }

    private boolean shouldShowScrollbar() {
        if (availableUnlocks == null || availableUnlocks.isEmpty()) {
            return false;
        }

        return getMaxScrollOffset() > 0;
    }

    private int getScrollbarTrackX() {
        return imageX + (int) (imageWidth * 0.875F);
    }

    private int getScrollbarTrackY() {
        return getListTopY() + 24;
    }

    private int getScrollbarTrackWidth() {
        return Math.max(4, (int) (imageWidth * 0.008F));
    }

    private int getScrollbarTrackHeight() {
        return getVisibleRowCount() * ROW_HEIGHT;
    }

    private int getScrollbarThumbHeight(int trackHeight) {
        int visibleRows = getVisibleRowCount();

        if (availableUnlocks == null || availableUnlocks.isEmpty()) {
            return trackHeight;
        }

        float visibleRatio = visibleRows / (float) availableUnlocks.size();
        int thumbHeight = (int) (trackHeight * visibleRatio);

        return Math.max(18, Math.min(trackHeight, thumbHeight));
    }

    private int getScrollbarThumbY() {
        int trackY = getScrollbarTrackY();
        int trackHeight = getScrollbarTrackHeight();
        int thumbHeight = getScrollbarThumbHeight(trackHeight);
        int travelHeight = trackHeight - thumbHeight;
        int maxScrollOffset = getMaxScrollOffset();

        if (travelHeight <= 0 || maxScrollOffset <= 0) {
            return trackY;
        }

        return trackY + (int) ((scrollOffset / (float) maxScrollOffset) * travelHeight);
    }

    private boolean isOverScrollbarThumb(double mouseX, double mouseY) {
        if (!shouldShowScrollbar()) {
            return false;
        }

        int trackX = getScrollbarTrackX();
        int trackWidth = getScrollbarTrackWidth();
        int trackHeight = getScrollbarTrackHeight();
        int thumbY = getScrollbarThumbY();
        int thumbHeight = getScrollbarThumbHeight(trackHeight);

        return isInside(mouseX, mouseY, trackX - 2, thumbY, trackWidth + 4, thumbHeight);
    }

    private void updateScrollOffsetFromScrollbarDrag(double mouseY) {
        int trackY = getScrollbarTrackY();
        int trackHeight = getScrollbarTrackHeight();
        int thumbHeight = getScrollbarThumbHeight(trackHeight);
        int travelHeight = trackHeight - thumbHeight;
        int maxScrollOffset = getMaxScrollOffset();

        if (travelHeight <= 0 || maxScrollOffset <= 0) {
            scrollOffset = 0;
            return;
        }

        int desiredThumbY = (int) mouseY - scrollbarDragOffsetY;
        int minThumbY = trackY;
        int maxThumbY = trackY + travelHeight;

        if (desiredThumbY < minThumbY) {
            desiredThumbY = minThumbY;
        }

        if (desiredThumbY > maxThumbY) {
            desiredThumbY = maxThumbY;
        }

        float scrollRatio = (desiredThumbY - trackY) / (float) travelHeight;
        scrollOffset = Math.round(scrollRatio * maxScrollOffset);

        clampScrollOffset();
    }

    private void drawUnlockTooltip(GuiGraphicsExtractor graphics, UnlockDefinition unlock, int mouseX, int mouseY) {
        List<String> lines = new ArrayList<>();

        lines.add(unlock.getDisplayName());
        lines.add("Cost: " + unlock.getCost() + " Credits");
        lines.add("Quantity: " + unlock.getQuantity());

        if (unlock.isOneTime()) {
            lines.add("One-Time Purchase");

            if (profile.hasUnlock(unlock.getId())) {
                lines.add("Already Owned");
            } else {
                lines.add("Not Owned");
            }
        } else {
            lines.add("Repeatable Purchase");
        }

        if (!profile.canAfford(unlock.getCost())) {
            lines.add("Not Enough Credits");
        }

        int tooltipWidth = 0;

        for (String line : lines) {
            tooltipWidth = Math.max(tooltipWidth, this.font.width(line));
        }

        int tooltipX = mouseX + 12;
        int tooltipY = mouseY + 12;
        int tooltipHeight = lines.size() * 12 + 8;

        int pageRight = getTooltipRightLimitX();

        if (tooltipX + tooltipWidth + 12 > pageRight) {
            tooltipX = pageRight - tooltipWidth - 12;
        }

        if (tooltipX < imageX + 8) {
            tooltipX = imageX + 8;
        }

        if (tooltipY + tooltipHeight > this.height) {
            tooltipY = mouseY - tooltipHeight - 8;
        }

        graphics.fill(
                tooltipX - 4,
                tooltipY - 4,
                tooltipX + tooltipWidth + 8,
                tooltipY + tooltipHeight,
                0xE0F3E0B8
        );

        graphics.fill(tooltipX - 5, tooltipY - 5, tooltipX + tooltipWidth + 9, tooltipY - 4, 0xFF3B2A1A);
        graphics.fill(tooltipX - 5, tooltipY + tooltipHeight, tooltipX + tooltipWidth + 9, tooltipY + tooltipHeight + 1, 0xFF3B2A1A);
        graphics.fill(tooltipX - 5, tooltipY - 5, tooltipX - 4, tooltipY + tooltipHeight + 1, 0xFF3B2A1A);
        graphics.fill(tooltipX + tooltipWidth + 8, tooltipY - 5, tooltipX + tooltipWidth + 9, tooltipY + tooltipHeight + 1, 0xFF3B2A1A);

        int textY = tooltipY;

        for (int i = 0; i < lines.size(); i++) {
            int color = i == 0 ? 0xFF3B2A1A : 0xFF5A3A22;
            graphics.text(this.font, Component.literal(lines.get(i)), tooltipX, textY, color, false);
            textY += 12;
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

    private int getQuantityColumnX() {
        return imageX + (int) (imageWidth * 0.600F);
    }

    private int getCostColumnX() {
        return imageX + (int) (imageWidth * 0.735F);
    }

    private int getRowHighlightRightX() {
        return imageX + (int) (imageWidth * 0.900F);
    }

    private int getRowHitboxWidth() {
        return getRowHighlightRightX() - getListX();
    }

    private int getTooltipRightLimitX() {
        return imageX + (int) (imageWidth * 0.820F);
    }

    private int getVisibleRowCount() {
        int firstRowY = getListTopY() + 24;
        int bottomLimit = getListBottomY();
        return Math.max(0, (bottomLimit - firstRowY) / ROW_HEIGHT);
    }

    private int getMaxScrollOffset() {
        int visibleRows = getVisibleRowCount();
        return Math.max(0, availableUnlocks.size() - visibleRows);
    }

    private void clampScrollOffset() {
        if (availableUnlocks == null || availableUnlocks.isEmpty()) {
            scrollOffset = 0;
            draggingScrollbar = false;
            return;
        }

        int maxScrollOffset = getMaxScrollOffset();

        if (scrollOffset < 0) {
            scrollOffset = 0;
        }

        if (scrollOffset > maxScrollOffset) {
            scrollOffset = maxScrollOffset;
        }

        if (maxScrollOffset <= 0) {
            draggingScrollbar = false;
        }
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
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        updateLayout();

        if (availableUnlocks.isEmpty()) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }

        int x = getListX();
        int y = getListTopY() + 24;
        int height = getVisibleRowCount() * ROW_HEIGHT;

        boolean overList = isInside(mouseX, mouseY, x, y, getRowHitboxWidth(), height);
        boolean overScrollbar = isInside(
                mouseX,
                mouseY,
                getScrollbarTrackX() - 4,
                getScrollbarTrackY(),
                getScrollbarTrackWidth() + 8,
                getScrollbarTrackHeight()
        );

        if (!overList && !overScrollbar) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }

        if (scrollY > 0.0D) {
            scrollOffset--;
        } else if (scrollY < 0.0D) {
            scrollOffset++;
        } else {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }

        clampScrollOffset();
        return true;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        updateLayout();
        clampScrollOffset();

        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();

        if (isOverCloseButton(mouseX, mouseY)) {
            returnToStorefront();
            return true;
        }

        if (isOverScrollbarThumb(mouseX, mouseY)) {
            draggingScrollbar = true;
            scrollbarDragOffsetY = (int) mouseY - getScrollbarThumbY();
            return true;
        }

        int x = getListX();
        int y = getListTopY() + 24;
        int visibleRows = getVisibleRowCount();

        for (int visibleIndex = 0; visibleIndex < visibleRows; visibleIndex++) {
            int itemIndex = scrollOffset + visibleIndex;

            if (itemIndex >= availableUnlocks.size()) {
                break;
            }

            UnlockDefinition unlock = availableUnlocks.get(itemIndex);

            if (isInside(mouseX, mouseY, x, y, getRowHitboxWidth(), ROW_HEIGHT)) {
                handleBuyAttempt(unlock);
                return true;
            }

            y += ROW_HEIGHT;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
        if (draggingScrollbar && event.button() == 0) {
            updateLayout();
            updateScrollOffsetFromScrollbarDrag(event.y());
            return true;
        }

        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        if (event.button() == 0 && draggingScrollbar) {
            draggingScrollbar = false;
            return true;
        }

        return super.mouseReleased(event);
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