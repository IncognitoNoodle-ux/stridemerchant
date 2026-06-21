package com.stridemerchant.shop;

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
        private Boolean isOneTime = false;
        private String category;
        private String priceClass = "STANDARD";
        private String purchaseType;
        private String shopTab = "BLOCKS";
        private int sortOrder = 0;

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

        public Boolean getIsOneTime() {
            return isOneTime;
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

        public String getShopTab() {
            return shopTab;
        }

        public int getSortOrder() {
            return sortOrder;
        }

        public UnlockDefinition toUnlockDefinition() {
            String safeDisplayName = displayName;

            if (safeDisplayName == null || safeDisplayName.isBlank()) {
                safeDisplayName = id;
            }

            String safePriceClass = priceClass;

            if (safePriceClass == null || safePriceClass.isBlank()) {
                safePriceClass = "STANDARD";
            }

            String safePurchaseType = purchaseType;

            if (safePurchaseType == null || safePurchaseType.isBlank()) {
                safePurchaseType = Boolean.TRUE.equals(isOneTime) ? "ONE_TIME" : "REPEATABLE";
            }

            String safeShopTab = shopTab;

            if (safeShopTab == null || safeShopTab.isBlank()) {
                safeShopTab = "BLOCKS";
            }

            return UnlockDefinition.fromJson(
                    id,
                    safeDisplayName,
                    itemId,
                    cost,
                    quantity,
                    category,
                    safePriceClass,
                    safePurchaseType,
                    safeShopTab,
                    sortOrder
            );
        }
    }
}