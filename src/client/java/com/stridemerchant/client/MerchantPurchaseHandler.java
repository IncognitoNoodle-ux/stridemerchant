package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.shop.UnlockDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class MerchantPurchaseHandler {

    public static String tryBuy(
            Minecraft minecraft,
            GlobalCreditProfile profile,
            UnlockDefinition unlock,
            Function<UnlockDefinition, ItemStack> iconFactory,
            Function<UnlockDefinition, String> nameFactory
    ) {
        String itemName = nameFactory.apply(unlock);

        if (!profile.hasShopCategory(unlock.getCategory())) {
            return itemName + " is not unlocked yet.";
        }

        if (unlock.isOneTime() && profile.hasUnlock(unlock.getId())) {
            return itemName + " is already owned.";
        }

        if (!profile.canAfford(unlock.getCost())) {
            return "Not enough credits for " + itemName + ".";
        }

        if (minecraft == null || minecraft.player == null) {
            return "Could not buy " + itemName + ".";
        }

        ClientPurchaseSender.sendBuyUnlock(unlock);

        return "Buying " + itemName + "...";
    }
}