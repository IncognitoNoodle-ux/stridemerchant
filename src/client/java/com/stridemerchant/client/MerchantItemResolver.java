package com.stridemerchant.client;

import com.stridemerchant.shop.UnlockDefinition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MerchantItemResolver {

    public static ItemStack createIconStack(UnlockDefinition unlock) {
        try {
            Identifier id = Identifier.parse(unlock.getItemId());
            var reference = BuiltInRegistries.ITEM.get(id);

            if (reference.isPresent()) {
                return new ItemStack(reference.get().value());
            }
        } catch (Exception ignored) {
        }

        return Items.BARRIER.getDefaultInstance();
    }

    public static String getLocalizedUnlockName(UnlockDefinition unlock) {
        ItemStack stack = createIconStack(unlock);

        if (stack.isEmpty() || stack.is(Items.BARRIER)) {
            return unlock.getId();
        }

        return stack.getHoverName().getString();
    }
}