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
                "stone_oak_log",
                "Oak Log",
                "minecraft:oak_log",
                8,
                ShopCategory.STONE,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "stone_spruce_log",
                "Spruce Log",
                "minecraft:spruce_log",
                8,
                ShopCategory.STONE,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "stone_coal",
                "Coal",
                "minecraft:coal",
                10,
                ShopCategory.STONE,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "stone_torch",
                "Torch",
                "minecraft:torch",
                6,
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
                "iron_iron_ingot",
                "Iron Ingot",
                "minecraft:iron_ingot",
                35,
                ShopCategory.IRON,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "iron_glass",
                "Glass",
                "minecraft:glass",
                20,
                ShopCategory.IRON,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "iron_copper_ingot",
                "Copper Ingot",
                "minecraft:copper_ingot",
                25,
                ShopCategory.IRON,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "iron_lantern",
                "Lantern",
                "minecraft:lantern",
                45,
                ShopCategory.IRON,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "diamond_diamond",
                "Diamond",
                "minecraft:diamond",
                150,
                ShopCategory.DIAMOND,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "diamond_emerald",
                "Emerald",
                "minecraft:emerald",
                125,
                ShopCategory.DIAMOND,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "diamond_redstone_block",
                "Redstone Block",
                "minecraft:redstone_block",
                100,
                ShopCategory.DIAMOND,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "diamond_quartz_block",
                "Quartz Block",
                "minecraft:quartz_block",
                90,
                ShopCategory.DIAMOND,
                PriceClass.STANDARD
        ));

        register(new UnlockDefinition(
                "netherite_ancient_debris",
                "Ancient Debris",
                "minecraft:ancient_debris",
                750,
                ShopCategory.NETHERITE,
                PriceClass.LUXURY
        ));

        register(new UnlockDefinition(
                "netherite_netherite_scrap",
                "Netherite Scrap",
                "minecraft:netherite_scrap",
                1000,
                ShopCategory.NETHERITE,
                PriceClass.LUXURY
        ));

        register(new UnlockDefinition(
                "netherite_blaze_rod",
                "Blaze Rod",
                "minecraft:blaze_rod",
                300,
                ShopCategory.NETHERITE,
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

        register(new UnlockDefinition(
                "ender_shulker_shell",
                "Shulker Shell",
                "minecraft:shulker_shell",
                2500,
                ShopCategory.ENDER,
                PriceClass.LUXURY
        ));

        register(new UnlockDefinition(
                "ender_chorus_fruit",
                "Chorus Fruit",
                "minecraft:chorus_fruit",
                500,
                ShopCategory.ENDER,
                PriceClass.STANDARD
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