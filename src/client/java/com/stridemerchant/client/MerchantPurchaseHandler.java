package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.profile.GlobalCreditProfileManager;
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

        ItemStack stackToDeliver = iconFactory.apply(unlock);
        stackToDeliver.setCount(unlock.getQuantity());

        if (stackToDeliver.isEmpty() || stackToDeliver.is(net.minecraft.world.item.Items.BARRIER)) {
            return "Could not find item for " + itemName + ".";
        }

        boolean added = minecraft.player.getInventory().add(stackToDeliver.copy());

        if (!added) {
            return "Inventory full. Make space, then buy " + itemName + ".";
        }

        boolean spent = profile.spendCredits(unlock.getCost());

        if (!spent) {
            return "Could not spend credits for " + itemName + ".";
        }

        if (unlock.isOneTime()) {
            profile.addUnlock(unlock.getId());
        }

        GlobalCreditProfileManager.saveProfile();

        return "Bought " + unlock.getQuantity() + "x " + itemName + "!";
    }
}