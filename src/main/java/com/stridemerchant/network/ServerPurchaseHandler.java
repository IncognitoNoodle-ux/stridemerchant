package com.stridemerchant.network;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.profile.PlayerCreditProfileManager;
import com.stridemerchant.shop.UnlockDefinition;
import com.stridemerchant.shop.UnlockRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ServerPurchaseHandler {

    private ServerPurchaseHandler() {
    }

    public static void handleBuyUnlock(ServerPlayer player, String unlockId) {

        if (player == null || unlockId == null || unlockId.isBlank()) {
            return;
        }

        UnlockDefinition unlock = UnlockRegistry.get(unlockId);

        if (unlock == null) {
            System.out.println("[StrideMerchant] Server purchase failed. Unknown unlock: " + unlockId);
            return;
        }

        GlobalCreditProfile profile =
                PlayerCreditProfileManager.getProfile(player);

        boolean purchased =
                UnlockRegistry.purchaseAvailableUnlock(profile, unlockId);

        if (!purchased) {
            return;
        }

        ItemStack stack = createPurchasedStack(unlock);

        if (stack.isEmpty()) {
            System.out.println("[StrideMerchant] Server purchase failed. Empty item stack: " + unlock.getItemId());
            return;
        }

        boolean added = player.getInventory().add(stack);

        if (!added) {
            player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }

        PlayerCreditProfileManager.saveProfile(player);
    }

    private static ItemStack createPurchasedStack(UnlockDefinition unlock) {

        try {

            Identifier id = Identifier.parse(unlock.getItemId());

            var reference = BuiltInRegistries.ITEM.get(id);

            if (reference.isPresent()) {
                Item item = reference.get().value();
                return new ItemStack(item, unlock.getQuantity());
            }

        } catch (Exception exception) {

            System.out.println("[StrideMerchant] Failed to resolve purchased item: " + unlock.getItemId());
            exception.printStackTrace();
        }

        return ItemStack.EMPTY;
    }
}