package com.stridemerchant.shop;

public enum ShopCategory {
    STONE("stone_shop"),
    IRON("iron_shop"),
    DIAMOND("diamond_shop"),
    NETHERITE("netherite_shop"),
    ENDER("ender_shop");

    private final String id;

    ShopCategory(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}