package com.stridemerchant.shop;

public class UnlockDefinition {

    private final String id;
    private final String displayName;
    private final String itemId;
    private final int cost;
    private final int quantity;
    private final ShopCategory category;
    private final PriceClass priceClass;
    private final PurchaseType purchaseType;
    private final ShopTab shopTab;
    private final int sortOrder;

    public UnlockDefinition(
            String id,
            String displayName,
            String itemId,
            int cost,
            int quantity,
            ShopCategory category,
            PriceClass priceClass,
            PurchaseType purchaseType
    ) {
        this(
                id,
                displayName,
                itemId,
                cost,
                quantity,
                category,
                priceClass,
                purchaseType,
                ShopTab.BLOCKS,
                0
        );
    }

    public UnlockDefinition(
            String id,
            String displayName,
            String itemId,
            int cost,
            int quantity,
            ShopCategory category,
            PriceClass priceClass,
            PurchaseType purchaseType,
            ShopTab shopTab,
            int sortOrder
    ) {
        this.id = id;
        this.displayName = displayName;
        this.itemId = itemId;
        this.cost = Math.max(0, cost);
        this.quantity = Math.max(1, quantity);
        this.category = category;
        this.priceClass = priceClass;
        this.purchaseType = purchaseType;
        this.shopTab = shopTab == null ? ShopTab.BLOCKS : shopTab;
        this.sortOrder = sortOrder;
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

    public int getQuantity() {
        return quantity;
    }

    public ShopCategory getCategory() {
        return category;
    }

    public PriceClass getPriceClass() {
        return priceClass;
    }

    public PurchaseType getPurchaseType() {
        return purchaseType;
    }

    public ShopTab getShopTab() {
        return shopTab;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public boolean isRepeatable() {
        return purchaseType == PurchaseType.REPEATABLE;
    }

    public boolean isOneTime() {
        return purchaseType == PurchaseType.ONE_TIME;
    }

    public static UnlockDefinition fromJson(
            String id,
            String displayName,
            String itemId,
            int cost,
            int quantity,
            String categoryId,
            String priceClassId,
            String purchaseTypeId
    ) {
        return fromJson(
                id,
                displayName,
                itemId,
                cost,
                quantity,
                categoryId,
                priceClassId,
                purchaseTypeId,
                "BLOCKS",
                0
        );
    }

    public static UnlockDefinition fromJson(
            String id,
            String displayName,
            String itemId,
            int cost,
            int quantity,
            String categoryId,
            String priceClassId,
            String purchaseTypeId,
            String shopTabId,
            int sortOrder
    ) {
        ShopCategory category = ShopCategory.valueOf(categoryId.toUpperCase());
        PriceClass priceClass = PriceClass.valueOf(priceClassId.toUpperCase());
        PurchaseType purchaseType = PurchaseType.valueOf(purchaseTypeId.toUpperCase());
        ShopTab shopTab = ShopTab.valueOf(shopTabId.toUpperCase());

        return new UnlockDefinition(
                id,
                displayName,
                itemId,
                cost,
                quantity,
                category,
                priceClass,
                purchaseType,
                shopTab,
                sortOrder
        );
    }

    @Override
    public String toString() {
        return "UnlockDefinition{" +
                "id='" + id + '\'' +
                ", displayName='" + displayName + '\'' +
                ", itemId='" + itemId + '\'' +
                ", cost=" + cost +
                ", quantity=" + quantity +
                ", category=" + category +
                ", priceClass=" + priceClass +
                ", purchaseType=" + purchaseType +
                ", shopTab=" + shopTab +
                ", sortOrder=" + sortOrder +
                '}';
    }
}