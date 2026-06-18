package com.step2craft.shop;

import com.step2craft.profile.GlobalCreditProfile;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UnlockRegistry {

    private static final Map<String, UnlockDefinition> UNLOCKS = new HashMap<>();

    static {
        register(new UnlockDefinition(
                "stone_cobblestone",
                "Cobblestone",
                "minecraft:cobblestone",
                5,
                ShopCategory.STONE,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "iron_moss_block",
                "Moss Block",
                "minecraft:moss_block",
                25,
                ShopCategory.IRON,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "diamond_sulphur_block",
                "Sulphur Block",
                "minecraft:sulphur_block",
                75,
                ShopCategory.DIAMOND,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "ender_elytra",
                "Elytra",
                "minecraft:elytra",
                10000,
                ShopCategory.ENDER,
                PriceClass.LUXURY
        ));
    }

    private static void register(UnlockDefinition definition) {
        UNLOCKS.put(definition.getId(), definition);
    }

    public static UnlockDefinition get(String id) {
        return UNLOCKS.get(id);
    }

    public static boolean exists(String id) {
        return UNLOCKS.containsKey(id);
    }

    public static Collection<UnlockDefinition> getAll() {
        return UNLOCKS.values();
    }

    public static List<UnlockDefinition> getAvailableFor(GlobalCreditProfile profile) {
        return UNLOCKS.values()
                .stream()
                .filter(unlock -> profile.hasShopCategory(unlock.getCategory()))
                .toList();
    }

    public static boolean purchaseAvailableUnlock(GlobalCreditProfile profile, String unlockId) {
        UnlockDefinition unlock = get(unlockId);

        if (unlock == null) {
            System.out.println("[Step2Craft] Purchase failed. Unlock does not exist: " + unlockId);
            return false;
        }

        if (!profile.hasShopCategory(unlock.getCategory())) {
            System.out.println("[Step2Craft] Purchase failed. Locked shop category: " + unlock.getCategory());
            return false;
        }

        if (profile.hasUnlock(unlockId)) {
            System.out.println("[Step2Craft] Purchase failed. Already owned: " + unlockId);
            return false;
        }

        if (!profile.canAfford(unlock.getCost())) {
            System.out.println("[Step2Craft] Purchase failed. Insufficient credits. Cost: " + unlock.getCost());
            return false;
        }

        boolean spent = profile.spendCredits(unlock.getCost());

        if (!spent) {
            System.out.println("[Step2Craft] Purchase failed during credit spend: " + unlockId);
            return false;
        }

        profile.addUnlock(unlockId);

        System.out.println("[Step2Craft] Purchase successful: " + unlock.getDisplayName());
        System.out.println("[Step2Craft] Remaining credits: " + profile.getTotalCredits());

        return true;
    }
}