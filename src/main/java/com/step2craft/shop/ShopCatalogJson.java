package com.step2craft.shop;

import java.util.ArrayList;
import java.util.List;

public class ShopCatalogJson {

    private List<ShopItemJson> items = new ArrayList<>();

    public List<ShopItemJson> getItems() {
        return items;
    }

    public static class ShopItemJson {

        private String id;
        private String displayName;
        private String itemId;
        private int cost;
        private int quantity = 1;
        private String category;
        private String priceClass;
        private String purchaseType = "REPEATABLE";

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

        public String getCategory() {
            return category;
        }

        public String getPriceClass() {
            return priceClass;
        }

        public String getPurchaseType() {
            return purchaseType;
        }

        public UnlockDefinition toUnlockDefinition() {
            return UnlockDefinition.fromJson(
                    id,
                    displayName,
                    itemId,
                    cost,
                    quantity,
                    category,
                    priceClass,
                    purchaseType
            );
        }
    }
}