package com.step2craft.shop;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import com.step2craft.profile.GlobalCreditProfile;
import java.util.List;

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
}