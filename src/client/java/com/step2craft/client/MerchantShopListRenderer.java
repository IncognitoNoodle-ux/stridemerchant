package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import com.step2craft.shop.UnlockDefinition;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class MerchantShopListRenderer {

    public static UnlockDefinition drawShopList(
            GuiGraphicsExtractor graphics,
            Font font,
            GlobalCreditProfile profile,
            String feedbackMessage,
            java.util.List<UnlockDefinition> filteredUnlocks,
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

            if (hovered) {
                hoveredUnlock = unlock;
                graphics.fill(x - 6, y - 3, rowHighlightRightX, y + rowHeight - 3, 0x40FFD700);
            }

            boolean affordable = profile.canAfford(unlock.getCost());
            int rowColor = affordable ? 0xFF222222 : 0xFF444444;

            ItemStack iconStack = iconFactory.apply(unlock);
            iconStack.setCount(unlock.getQuantity());

            graphics.item(iconStack, x, y);
            graphics.text(font, Component.literal(iconStack.getHoverName().getString()), x + 24, y + 1, rowColor, false);
            graphics.text(font, Component.literal("x" + unlock.getQuantity()), quantityColumnX, y + 1, rowColor, false);
            graphics.text(font, Component.literal(String.valueOf(unlock.getCost())), costColumnX, y + 1, rowColor, false);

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

    private static boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x &&
                mouseX <= x + width &&
                mouseY >= y &&
                mouseY <= y + height;
    }
}