package com.stridemerchant.client;

import com.stridemerchant.shop.ShopTab;
import com.stridemerchant.shop.UnlockDefinition;

import java.util.List;

public class MerchantTabState {

    private ShopTab selectedTab = ShopTab.BLOCKS;

    public ShopTab getSelectedTab() {
        return selectedTab;
    }

    public void setSelectedTab(ShopTab selectedTab) {
        this.selectedTab = selectedTab;
    }

    public boolean hasItemsForTab(
            ShopTab tab,
            List<UnlockDefinition> availableUnlocks
    ) {
        if (availableUnlocks == null) {
            return false;
        }

        for (UnlockDefinition unlock : availableUnlocks) {
            if (unlock.getShopTab() == tab) {
                return true;
            }
        }

        return false;
    }

    public void ensureSelectedTabHasItems(
            List<UnlockDefinition> availableUnlocks
    ) {
        if (hasItemsForTab(selectedTab, availableUnlocks)) {
            return;
        }

        for (ShopTab tab : ShopTabLayout.VISIBLE_TABS) {
            if (hasItemsForTab(tab, availableUnlocks)) {
                selectedTab = tab;
                return;
            }
        }
    }

    public List<UnlockDefinition> getFilteredUnlocks(
            List<UnlockDefinition> availableUnlocks
    ) {
        if (availableUnlocks == null || availableUnlocks.isEmpty()) {
            return List.of();
        }

        return availableUnlocks.stream()
                .filter(unlock -> unlock.getShopTab() == selectedTab)
                .toList();
    }
}