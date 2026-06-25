package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.shop.UnlockDefinition;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class MerchantShopListRenderer {

    private static final Identifier LOCK_TEXTURE =
            Identifier.parse("stridemerchant:textures/gui/merchant_lock.png");

    private static final int LOCK_SOURCE_W = 430;
    private static final int LOCK_SOURCE_H = 448;
    private static final int LOCK_DRAW_SIZE = 12;

    public static UnlockDefinition drawShopList(
            GuiGraphicsExtractor graphics,
            Font font,
            GlobalCreditProfile profile,
            String feedbackMessage,
            java.util.List<UnlockDefinition> filteredUnlocks,
            UnlockDefinition selectedUnlock,
            int scrollOffset,
            int visibleRows,
            int rowHeight,
            int listX,
            int listTopY,
            int listBottomY,
            int rowHitboxWidth,
            int rowHighlightRightX,
            int quantityColumnX,
            int costColumnX,
            int mouseX,
            int mouseY,
            Function<UnlockDefinition, ItemStack> iconFactory
    ) {
        int x = listX;
        int y = listTopY;

        UnlockDefinition hoveredUnlock = null;

        graphics.text(font, Component.literal(feedbackMessage), x, y, 0xFF3B2A1A, false);
        y += 24;

        if (filteredUnlocks.isEmpty()) {
            graphics.text(font, Component.literal("No items in this tab."), x, y, 0xFF3B2A1A, false);
            return null;
        }

        for (int visibleIndex = 0; visibleIndex < visibleRows; visibleIndex++) {
            int itemIndex = scrollOffset + visibleIndex;

            if (itemIndex >= filteredUnlocks.size()) {
                break;
            }

            UnlockDefinition unlock = filteredUnlocks.get(itemIndex);

            boolean hovered = isInside(mouseX, mouseY, x, y, rowHitboxWidth, rowHeight);
            boolean selected = isSameUnlock(unlock, selectedUnlock);
            boolean tierLocked = !profile.hasShopCategory(unlock.getCategory());

            if (selected) {
                graphics.fill(x - 6, y - 3, rowHighlightRightX, y + rowHeight - 3, 0x66FFD700);
            } else if (hovered) {
                hoveredUnlock = unlock;
                graphics.fill(x - 6, y - 3, rowHighlightRightX, y + rowHeight - 3, 0x40FFD700);
            }

            if (hovered) {
                hoveredUnlock = unlock;
            }

            if (tierLocked) {
                graphics.fill(x - 6, y - 3, rowHighlightRightX, y + rowHeight - 3, 0x55333333);
            }

            boolean affordable = profile.canAfford(unlock.getCost());
            int rowColor = getRowColor(affordable, tierLocked);

            ItemStack iconStack = iconFactory.apply(unlock);
            iconStack.setCount(unlock.getQuantity());

            graphics.item(iconStack, x, y);
            graphics.text(font, Component.literal(iconStack.getHoverName().getString()), x + 24, y + 1, rowColor, false);
            graphics.text(font, Component.literal("x" + unlock.getQuantity()), quantityColumnX, y + 1, rowColor, false);
            graphics.text(font, Component.literal(String.valueOf(unlock.getCost())), costColumnX, y + 1, rowColor, false);

            if (tierLocked) {
                drawLockIcon(graphics, costColumnX + 55, y + 2);
            }

            y += rowHeight;

            if (y + rowHeight > listBottomY && visibleIndex + 1 < visibleRows) {
                break;
            }
        }

        return hoveredUnlock;
    }

    public static UnlockDefinition getClickedUnlock(
            java.util.List<UnlockDefinition> filteredUnlocks,
            int scrollOffset,
            int visibleRows,
            int rowHeight,
            int listX,
            int listTopY,
            int rowHitboxWidth,
            double mouseX,
            double mouseY
    ) {
        int x = listX;
        int y = listTopY + 24;

        for (int visibleIndex = 0; visibleIndex < visibleRows; visibleIndex++) {
            int itemIndex = scrollOffset + visibleIndex;

            if (itemIndex >= filteredUnlocks.size()) {
                break;
            }

            UnlockDefinition unlock = filteredUnlocks.get(itemIndex);

            if (isInside(mouseX, mouseY, x, y, rowHitboxWidth, rowHeight)) {
                return unlock;
            }

            y += rowHeight;
        }

        return null;
    }

    private static int getRowColor(boolean affordable, boolean tierLocked) {
        if (tierLocked) {
            return 0xFF666666;
        }

        if (!affordable) {
            return 0xFF444444;
        }

        return 0xFF222222;
    }

    private static void drawLockIcon(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                LOCK_TEXTURE,
                x,
                y,
                0.0F,
                0.0F,
                LOCK_DRAW_SIZE,
                LOCK_DRAW_SIZE,
                LOCK_SOURCE_W,
                LOCK_SOURCE_H,
                LOCK_SOURCE_W,
                LOCK_SOURCE_H
        );
    }

    private static boolean isSameUnlock(UnlockDefinition first, UnlockDefinition second) {
        return first != null &&
                second != null &&
                first.getId().equals(second.getId());
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x &&
                mouseX <= x + width &&
                mouseY >= y &&
                mouseY <= y + height;
    }
}