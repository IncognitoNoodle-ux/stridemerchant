package com.stridemerchant.client;

import com.stridemerchant.shop.ShopTab;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.Predicate;

public class MerchantTabRenderer {

    private static final Identifier MERCHANT_TAB_NORMAL_TEXTURE =
            Identifier.parse("stridemerchant:textures/gui/merchant_tab_normal.png");

    private static final Identifier MERCHANT_TAB_HOVER_TEXTURE =
            Identifier.parse("stridemerchant:textures/gui/merchant_tab_hover.png");

    private static final Identifier MERCHANT_TAB_SELECTED_TEXTURE =
            Identifier.parse("stridemerchant:textures/gui/merchant_tab_selected.png");

    private static final int TAB_TEX_W = 256;
    private static final int TAB_TEX_H = 64;

    public static void drawTabs(
            GuiGraphicsExtractor graphics,
            Font font,
            int imageX,
            int imageY,
            int imageWidth,
            int imageHeight,
            int mouseX,
            int mouseY,
            ShopTab selectedTab,
            Predicate<ShopTab> hasItemsForTab
    ) {
        int tabX = ShopTabLayout.getTabX(imageX, imageWidth);
        int tabY = ShopTabLayout.getTabTopY(imageY, imageHeight);
        int tabWidth = ShopTabLayout.getTabWidth(imageWidth);
        int tabHeight = ShopTabLayout.getTabHeight();

        for (ShopTab tab : ShopTabLayout.VISIBLE_TABS) {
            if (!hasItemsForTab.test(tab)) {
                continue;
            }

            boolean selected = tab == selectedTab;
            boolean hovered = isInside(mouseX, mouseY, tabX, tabY, tabWidth, tabHeight);

            Identifier tabTexture = MERCHANT_TAB_NORMAL_TEXTURE;

            if (selected) {
                tabTexture = MERCHANT_TAB_SELECTED_TEXTURE;
            } else if (hovered) {
                tabTexture = MERCHANT_TAB_HOVER_TEXTURE;
            }

            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    tabTexture,
                    tabX,
                    tabY,
                    0.0F,
                    0.0F,
                    tabWidth,
                    tabHeight,
                    TAB_TEX_W,
                    TAB_TEX_H,
                    TAB_TEX_W,
                    TAB_TEX_H
            );

            String label = ShopTabLayout.getTabLabel(tab);
            int textColor = selected ? 0xFF2A1A0F : 0xFF3B2A1A;
            int textX = tabX + (tabWidth - font.width(label)) / 2;
            int textY = tabY + (tabHeight - 8) / 2;

            graphics.text(
                    font,
                    Component.literal(label),
                    textX,
                    textY,
                    textColor,
                    false
            );

            tabY += tabHeight + ShopTabLayout.getTabGap();
        }
    }

    public static ShopTab getClickedTab(
            double mouseX,
            double mouseY,
            int imageX,
            int imageY,
            int imageWidth,
            int imageHeight,
            Predicate<ShopTab> hasItemsForTab
    ) {
        int tabX = ShopTabLayout.getTabX(imageX, imageWidth);
        int tabY = ShopTabLayout.getTabTopY(imageY, imageHeight);
        int tabWidth = ShopTabLayout.getTabWidth(imageWidth);
        int tabHeight = ShopTabLayout.getTabHeight();

        for (ShopTab tab : ShopTabLayout.VISIBLE_TABS) {
            if (!hasItemsForTab.test(tab)) {
                continue;
            }

            if (isInside(mouseX, mouseY, tabX, tabY, tabWidth, tabHeight)) {
                return tab;
            }

            tabY += tabHeight + ShopTabLayout.getTabGap();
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