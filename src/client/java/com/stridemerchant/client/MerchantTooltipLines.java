package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.shop.UnlockDefinition;

import java.util.ArrayList;
import java.util.List;

public class MerchantTooltipLines {

    public static List<String> build(
            GlobalCreditProfile profile,
            UnlockDefinition unlock
    ) {
        List<String> lines = new ArrayList<>();

        String itemName = MerchantItemResolver.getLocalizedUnlockName(unlock);

        lines.add(itemName);
        lines.add("Cost: " + unlock.getCost() + " Credits");
        lines.add("Quantity: " + unlock.getQuantity());
        lines.add(unlock.isOneTime()
                ? "One-Time Purchase"
                : "Repeatable Purchase");

        if (!profile.canAfford(unlock.getCost())) {
            lines.add("Not Enough Credits");
        }

        return lines;
    }

    private MerchantTooltipLines() {
    }
}