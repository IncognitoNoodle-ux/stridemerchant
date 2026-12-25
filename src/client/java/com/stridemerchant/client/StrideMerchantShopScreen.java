package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.shop.ShopCategory;
import com.stridemerchant.shop.ShopTab;
import com.stridemerchant.shop.UnlockDefinition;
import com.stridemerchant.shop.UnlockRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Comparator;
import java.util.List;

public class StrideMerchantShopScreen extends Screen {

    private static final Identifier TRADE_TEXTURE =
            Identifier.parse("stridemerchant:textures/gui/stridemerchant_trade_screen.png");

    private GlobalCreditProfile profile;
    private final MerchantLayout layout = new MerchantLayout();
    private final MerchantScrollbar scrollbar = new MerchantScrollbar();
    private final MerchantTabState tabState = new MerchantTabState();

    private List<UnlockDefinition> availableUnlocks;
    private UnlockDefinition selectedUnlock = null;
    private String feedbackMessage = Component.translatable(
            "gui.stridemerchant.merchant.click_to_buy"
    ).getString();
    private int scrollOffset = 0;

    public StrideMerchantShopScreen(GlobalCreditProfile profile) {
        super(Component.literal("StrideMerchant Shop"));
        this.profile = profile;
        refreshAvailableUnlocks();
    }

    private void refreshAvailableUnlocks() {
        this.availableUnlocks = getVisibleUnlocksForProfile();
        tabState.ensureSelectedTabHasItems(availableUnlocks);
        clearSelectedUnlockIfMissing();
        clampScrollOffset();
    }

    private List<UnlockDefinition> getVisibleUnlocksForProfile() {
        ShopCategory nextLockedCategory = getNextLockedCategory();

        return UnlockRegistry.getAll()
                .stream()
                .filter(unlock -> profile.hasShopCategory(unlock.getCategory()) ||
                        unlock.getCategory() == nextLockedCategory)
                .sorted(Comparator
                        .comparingInt((UnlockDefinition unlock) -> unlock.getCategory().ordinal())
                        .thenComparing(unlock -> unlock.getShopTab().ordinal())
                        .thenComparingInt(UnlockDefinition::getSortOrder)
                        .thenComparing(UnlockDefinition::getId))
                .toList();
    }

    private ShopCategory getNextLockedCategory() {
        for (ShopCategory category : ShopCategory.values()) {
            if (!profile.hasShopCategory(category)) {
                return category;
            }
        }

        return null;
    }

    private boolean isLockedTierUnlock(UnlockDefinition unlock) {
        return unlock != null && !profile.hasShopCategory(unlock.getCategory());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

        profile = ClientProfileCache.getProfile();
        refreshAvailableUnlocks();
        layout.update(this.width, this.height);
        clampScrollOffset();

        drawBackground(graphics);
        MerchantHeaderRenderer.drawMerchantIntro(graphics, this.font, layout);
        MerchantHeaderRenderer.drawStatusText(graphics, this.font, layout, profile);
        drawTabs(graphics, mouseX, mouseY);
        drawShopList(graphics, mouseX, mouseY);
        drawScrollbar(graphics);
    }

    private void drawBackground(GuiGraphicsExtractor graphics) {
        graphics.blit(
                GuiPipeline.TEXTURED,
                TRADE_TEXTURE,
                layout.imageX(),
                layout.imageY(),
                0.0F,
                0.0F,
                layout.imageWidth(),
                layout.imageHeight(),
                MerchantLayout.TEX_W,
                MerchantLayout.TEX_H,
                MerchantLayout.TEX_W,
                MerchantLayout.TEX_H
        );
    }

    private void drawTabs(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        MerchantTabRenderer.drawTabs(
                graphics,
                this.font,
                layout.imageX(),
                layout.imageY(),
                layout.imageWidth(),
                layout.imageHeight(),
                mouseX,
                mouseY,
                tabState.getSelectedTab(),
                tab -> tabState.hasItemsForTab(tab, availableUnlocks)
        );
    }

    private void drawShopList(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        UnlockDefinition hoveredUnlock = MerchantShopListRenderer.drawShopList(
                graphics,
                this.font,
                profile,
                feedbackMessage,
                getFilteredUnlocks(),
                selectedUnlock,
                scrollOffset,
                layout.visibleRowCount(),
                MerchantLayout.ROW_HEIGHT,
                layout.listX(),
                layout.listTopY(),
                layout.listBottomY(),
                layout.rowHitboxWidth(),
                layout.rowHighlightRightX(),
                layout.quantityColumnX(),
                layout.costColumnX(),
                mouseX,
                mouseY,
                MerchantItemResolver::createIconStack
        );

        if (hoveredUnlock != null) {
            drawUnlockTooltip(graphics, hoveredUnlock, mouseX, mouseY);
        }
    }

    private void drawScrollbar(GuiGraphicsExtractor graphics) {
        scrollbar.draw(
                graphics,
                scrollOffset,
                getMaxScrollOffset(),
                layout.scrollbarTrackX(),
                layout.scrollbarTrackY(),
                layout.scrollbarTrackWidth(),
                layout.scrollbarTrackHeight(),
                layout.visibleRowCount(),
                getFilteredUnlocks().size()
        );
    }

    private void drawUnlockTooltip(GuiGraphicsExtractor graphics, UnlockDefinition unlock, int mouseX, int mouseY) {
        MerchantTooltipRenderer.drawTooltip(
                graphics,
                this.font,
                MerchantTooltipLines.build(profile, unlock),
                mouseX,
                mouseY,
                this.height,
                layout.imageX(),
                layout.tooltipRightLimitX()
        );
    }

    private List<UnlockDefinition> getFilteredUnlocks() {
        return tabState.getFilteredUnlocks(availableUnlocks);
    }

    private int getMaxScrollOffset() {
        return Math.max(0, getFilteredUnlocks().size() - layout.visibleRowCount());
    }

    private void clampScrollOffset() {
        int maxScrollOffset = getMaxScrollOffset();

        if (scrollOffset < 0) {
            scrollOffset = 0;
        }

        if (scrollOffset > maxScrollOffset) {
            scrollOffset = maxScrollOffset;
        }

        if (maxScrollOffset <= 0) {
            scrollbar.stopDragging();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        layout.update(this.width, this.height);

        if (getFilteredUnlocks().isEmpty()) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }

        boolean overList = layout.isOverList(mouseX, mouseY);

        boolean overScrollbar = scrollbar.isOverTrack(
                mouseX,
                mouseY,
                layout.scrollbarTrackX(),
                layout.scrollbarTrackY(),
                layout.scrollbarTrackWidth(),
                layout.scrollbarTrackHeight()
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
    protected void init() {
        addWidget(new ShopClickHandler());
    }

    private void handleClick(double mouseX, double mouseY) {
        layout.update(this.width, this.height);
        clampScrollOffset();

        if (layout.isOverCloseButton(mouseX, mouseY)) {
            clearPurchaseSelection();
            returnToStorefront();
            return;
        }

        if (handleTabClick(mouseX, mouseY)) {
            return;
        }

        if (scrollbar.tryStartDrag(
                mouseX,
                mouseY,
                scrollOffset,
                getMaxScrollOffset(),
                layout.scrollbarTrackX(),
                layout.scrollbarTrackY(),
                layout.scrollbarTrackWidth(),
                layout.scrollbarTrackHeight(),
                layout.visibleRowCount(),
                getFilteredUnlocks().size()
        )) {
            return;
        }

        handleShopListClick(mouseX, mouseY);
    }

    private boolean handleTabClick(double mouseX, double mouseY) {
        ShopTab clickedTab = MerchantTabRenderer.getClickedTab(
                mouseX,
                mouseY,
                layout.imageX(),
                layout.imageY(),
                layout.imageWidth(),
                layout.imageHeight(),
                tab -> tabState.hasItemsForTab(tab, availableUnlocks)
        );

        if (clickedTab == null) {
            return false;
        }

        tabState.setSelectedTab(clickedTab);
        scrollOffset = 0;
        scrollbar.stopDragging();
        clearPurchaseSelection();
        feedbackMessage = Component.translatable(
                "gui.stridemerchant.merchant.click_to_buy"
        ).getString();
        return true;
    }

    private boolean handleShopListClick(double mouseX, double mouseY) {
        UnlockDefinition clickedUnlock = MerchantShopListRenderer.getClickedUnlock(
                getFilteredUnlocks(),
                scrollOffset,
                layout.visibleRowCount(),
                MerchantLayout.ROW_HEIGHT,
                layout.listX(),
                layout.listTopY(),
                layout.rowHitboxWidth(),
                mouseX,
                mouseY
        );

        if (clickedUnlock == null) {
            return false;
        }

        if (isLockedTierUnlock(clickedUnlock)) {
            clearPurchaseSelection();
            feedbackMessage = Component.translatable(
                    "gui.stridemerchant.merchant.tier_locked"
            ).getString();
            return true;
        }

        if (!isSameUnlock(clickedUnlock, selectedUnlock)) {
            selectedUnlock = clickedUnlock;
            feedbackMessage = Component.translatable(
                    "gui.stridemerchant.merchant.confirm_purchase"
            ).getString();
            return true;
        }

        handleBuyAttempt(clickedUnlock);
        return true;
    }

    private void handleDrag(double mouseY) {
        if (scrollbar.isDragging()) {
            layout.update(this.width, this.height);

            scrollOffset = scrollbar.getScrollOffsetFromDrag(
                    mouseY,
                    getMaxScrollOffset(),
                    layout.scrollbarTrackY(),
                    layout.scrollbarTrackHeight(),
                    layout.visibleRowCount(),
                    getFilteredUnlocks().size()
            );

            clampScrollOffset();
        }
    }

    private void handleRelease() {
        if (scrollbar.isDragging()) {
            scrollbar.stopDragging();
        }
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == 256) {
            clearPurchaseSelection();
            returnToStorefront();
            return true;
        }

        return super.keyPressed(event);
    }

    private void returnToStorefront() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(new StrideMerchantShopCounterScreen(profile));
        }
    }

    private void handleBuyAttempt(UnlockDefinition unlock) {
        clearPurchaseSelection();

        feedbackMessage = MerchantPurchaseHandler.tryBuy(
                this.minecraft,
                profile,
                unlock,
                MerchantItemResolver::createIconStack,
                MerchantItemResolver::getLocalizedUnlockName
        );

        refreshAvailableUnlocks();
    }

    private void clearPurchaseSelection() {
        selectedUnlock = null;
    }

    private void clearSelectedUnlockIfMissing() {
        if (selectedUnlock == null) {
            return;
        }

        boolean stillVisible = getFilteredUnlocks()
                .stream()
                .anyMatch(unlock -> isSameUnlock(unlock, selectedUnlock));

        if (!stillVisible) {
            clearPurchaseSelection();
        }
    }

    private boolean isSameUnlock(UnlockDefinition first, UnlockDefinition second) {
        return first != null &&
                second != null &&
                first.getId().equals(second.getId());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class ShopClickHandler implements GuiEventListener, NarratableEntry {
        private boolean focused;
        @Override public boolean isMouseOver(double x, double y) { return true; }
        @Override public void setFocused(boolean f) { focused = f; }
        @Override public boolean isFocused() { return focused; }
        @Override public NarrationPriority narrationPriority(NarrationTrigger trigger) { return NarrationPriority.NONE; }
        @Override public void updateNarration(NarrationElementOutput o) {}
        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (event.button() == 1) { handleClick(event.x(), event.y()); return true; }
            return false;
        }
        @Override
        public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
            if (event.button() == 1) { handleDrag(event.y()); return true; }
            return false;
        }
        @Override
        public boolean mouseReleased(MouseButtonEvent event) {
            if (event.button() == 1) { handleRelease(); return true; }
            return false;
        }
    }
}