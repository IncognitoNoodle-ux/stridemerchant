package com.step2craft.shop;

public class UnlockDefinition {

    private final String id;
    private final String displayName;
    private final String itemId;
    private final int cost;
    private final ShopCategory category;
    private final PriceClass priceClass;

    public UnlockDefinition(
            String id,
            String displayName,
            String itemId,
            int cost,
            ShopCategory category,
            PriceClass priceClass
    ) {
        this.id = id;
        this.displayName = displayName;
        this.itemId = itemId;
        this.cost = Math.max(0, cost);
        this.category = category;
        this.priceClass = priceClass;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getItemId() {
        return itemId;
    }

    public int getCost() {
        return cost;
    }

    public ShopCategory getCategory() {
        return category;
    }

    public PriceClass getPriceClass() {
        return priceClass;
    }
}