package com.stridemerchant.client;

import com.stridemerchant.shop.ShopTab;

public class ShopTabLayout {

    public static final ShopTab[] VISIBLE_TABS = {
            ShopTab.BLOCKS,
            ShopTab.RESOURCES,
            ShopTab.WOOD,
            ShopTab.MOB_DROPS,
            ShopTab.TOOLS,
            ShopTab.UTILITY,
            ShopTab.BIOMES,
            ShopTab.NETHER,
            ShopTab.END
    };

    public static String getTabLabel(ShopTab tab) {
        return switch (tab) {
            case BLOCKS -> "Blocks";
            case RESOURCES -> "Resources";
            case WOOD -> "Wood";
            case MOB_DROPS -> "Mob Drops";
            case TOOLS -> "Tools";
            case UTILITY -> "Utility";
            case BIOMES -> "Biomes";
            case NETHER -> "Nether";
            case END -> "End";
        };
    }

    public static int getTabX(int imageX, int imageWidth) {
        return imageX + (int) (imageWidth * 0.235F);
    }

    public static int getTabTopY(int imageY, int imageHeight) {
        return imageY + (int) (imageHeight * 0.145F);
    }

    public static int getTabWidth(int imageWidth) {
        return (int) (imageWidth * 0.130F);
    }

    public static int getTabHeight() {
        return 28;
    }

    public static int getTabGap() {
        return 0;
    }
}