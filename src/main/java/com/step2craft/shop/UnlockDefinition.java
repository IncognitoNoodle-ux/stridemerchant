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

    /**
     * Future JSON support.
     * Converts string values loaded from JSON into a valid UnlockDefinition.
     */
    public static UnlockDefinition fromJson(
            String id,
            String displayName,
            String itemId,
            int cost,
            String categoryId,
            String priceClassId
    ) {
        ShopCategory category = ShopCategory.valueOf(categoryId.toUpperCase());
        PriceClass priceClass = PriceClass.valueOf(priceClassId.toUpperCase());

        return new UnlockDefinition(
                id,
                displayName,
                itemId,
                cost,
                category,
                priceClass
        );
    }

    @Override
    public String toString() {
        return "UnlockDefinition{" +
                "id='" + id + '\'' +
                ", displayName='" + displayName + '\'' +
                ", itemId='" + itemId + '\'' +
                ", cost=" + cost +
                ", category=" + category +
                ", priceClass=" + priceClass +
                '}';
    }
}