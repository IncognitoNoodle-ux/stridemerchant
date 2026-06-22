package com.stridemerchant.shop;

import com.stridemerchant.profile.GlobalCreditProfile;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UnlockRegistry {

    private static final Map<String, UnlockDefinition> UNLOCKS = new HashMap<>();

    static {
        loadCatalog();
    }

    private static void loadCatalog() {
        loadDefaultUnlocks();

        ShopCatalogLoader.createDefaultCatalogIfMissing(UNLOCKS.values());

        List<UnlockDefinition> jsonUnlocks = ShopCatalogLoader.loadFromConfig();

        if (jsonUnlocks.isEmpty()) {
            System.out.println("[StrideMerchant] Using hardcoded fallback shop catalog. Items: " + UNLOCKS.size());
            return;
        }

        UNLOCKS.clear();

        for (UnlockDefinition definition : jsonUnlocks) {
            register(definition);
        }

        System.out.println("[StrideMerchant] Using JSON shop catalog. Items: " + UNLOCKS.size());
    }

    private static void loadDefaultUnlocks() {
        UNLOCKS.clear();

        register(new UnlockDefinition("stone_cobblestone", "Cobblestone", "minecraft:cobblestone", 5, 16, ShopCategory.STONE, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.BLOCKS, 210));
        register(new UnlockDefinition("stone_oak_log", "Oak Log", "minecraft:oak_log", 8, 8, ShopCategory.STONE, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.WOOD, 510));
        register(new UnlockDefinition("stone_spruce_log", "Spruce Log", "minecraft:spruce_log", 8, 8, ShopCategory.STONE, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.WOOD, 520));
        register(new UnlockDefinition("stone_coal", "Coal", "minecraft:coal", 10, 8, ShopCategory.STONE, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 310));
        register(new UnlockDefinition("stone_torch", "Torch Pack", "minecraft:torch", 6, 16, ShopCategory.STONE, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.UTILITY, 410));

        register(new UnlockDefinition("iron_moss_block", "Moss Block", "minecraft:moss_block", 25, 8, ShopCategory.IRON, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.BIOMES, 310));
        register(new UnlockDefinition("iron_iron_ingot", "Iron Ingot", "minecraft:iron_ingot", 35, 4, ShopCategory.IRON, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 110));
        register(new UnlockDefinition("iron_glass", "Glass", "minecraft:glass", 20, 16, ShopCategory.IRON, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.BLOCKS, 170));
        register(new UnlockDefinition("iron_copper_ingot", "Copper Ingot", "minecraft:copper_ingot", 25, 8, ShopCategory.IRON, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 120));
        register(new UnlockDefinition("iron_lantern", "Lantern", "minecraft:lantern", 45, 4, ShopCategory.IRON, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.UTILITY, 420));

        register(new UnlockDefinition("diamond_diamond", "Diamond", "minecraft:diamond", 150, 1, ShopCategory.DIAMOND, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 110));
        register(new UnlockDefinition("diamond_emerald", "Emerald", "minecraft:emerald", 125, 1, ShopCategory.DIAMOND, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 120));
        register(new UnlockDefinition("diamond_redstone_block", "Redstone Block", "minecraft:redstone_block", 100, 1, ShopCategory.DIAMOND, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 130));
        register(new UnlockDefinition("diamond_quartz_block", "Quartz Block", "minecraft:quartz_block", 90, 4, ShopCategory.DIAMOND, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.BLOCKS, 210));

        register(new UnlockDefinition("netherite_ancient_debris", "Ancient Debris", "minecraft:ancient_debris", 750, 1, ShopCategory.NETHERITE, PriceClass.LUXURY, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 110));
        register(new UnlockDefinition("netherite_netherite_scrap", "Netherite Scrap", "minecraft:netherite_scrap", 1000, 1, ShopCategory.NETHERITE, PriceClass.LUXURY, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 120));
        register(new UnlockDefinition("netherite_blaze_rod", "Blaze Rod", "minecraft:blaze_rod", 300, 1, ShopCategory.NETHERITE, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 130));

        register(new UnlockDefinition("ender_elytra", "Elytra", "minecraft:elytra", 10000, 1, ShopCategory.ENDER, PriceClass.LUXURY, PurchaseType.ONE_TIME, ShopTab.TOOLS, 910));
        register(new UnlockDefinition("ender_shulker_shell", "Shulker Shell", "minecraft:shulker_shell", 2500, 1, ShopCategory.ENDER, PriceClass.LUXURY, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 110));
        register(new UnlockDefinition("ender_chorus_fruit", "Chorus Fruit", "minecraft:chorus_fruit", 500, 8, ShopCategory.ENDER, PriceClass.STANDARD, PurchaseType.REPEATABLE, ShopTab.RESOURCES, 120));

        System.out.println("[StrideMerchant] Loaded default hardcoded shop catalog. Items: " + UNLOCKS.size());
    }

    private static void register(UnlockDefinition definition) {
        if (definition == null) {
            System.out.println("[StrideMerchant] Skipped null unlock definition.");
            return;
        }

        if (definition.getId() == null || definition.getId().isBlank()) {
            System.out.println("[StrideMerchant] Skipped unlock with missing id: " + definition);
            return;
        }

        UNLOCKS.put(definition.getId(), definition);
    }

    public static UnlockDefinition get(String id) {
        return UNLOCKS.get(id);
    }

    public static boolean exists(String id) {
        return UNLOCKS.containsKey(id);
    }

    public static Collection<UnlockDefinition> getAll() {
        return UNLOCKS.values()
                .stream()
                .sorted(getUnlockSortComparator())
                .toList();
    }

    public static List<UnlockDefinition> getAvailableFor(GlobalCreditProfile profile) {
        return UNLOCKS.values()
                .stream()
                .filter(unlock -> profile.hasShopCategory(unlock.getCategory()))
                .sorted(getUnlockSortComparator())
                .toList();
    }

    private static Comparator<UnlockDefinition> getUnlockSortComparator() {
        return Comparator
                .comparing((UnlockDefinition unlock) -> unlock.getShopTab().ordinal())
                .thenComparingInt(UnlockDefinition::getSortOrder)
                .thenComparing(UnlockDefinition::getId);
    }

    public static boolean purchaseAvailableUnlock(GlobalCreditProfile profile, String unlockId) {
        UnlockDefinition unlock = get(unlockId);

        if (unlock == null) {
            System.out.println("[StrideMerchant] Purchase failed. Unlock does not exist: " + unlockId);
            return false;
        }

        if (!profile.hasShopCategory(unlock.getCategory())) {
            System.out.println("[StrideMerchant] Purchase failed. Locked shop category: " + unlock.getCategory());
            return false;
        }

        if (unlock.isOneTime() && profile.hasUnlock(unlockId)) {
            System.out.println("[StrideMerchant] Purchase failed. Already owned one-time item: " + unlockId);
            return false;
        }

        if (!profile.canAfford(unlock.getCost())) {
            System.out.println("[StrideMerchant] Purchase failed. Insufficient credits. Cost: " + unlock.getCost());
            return false;
        }

        boolean spent = profile.spendCredits(unlock.getCost());

        if (!spent) {
            System.out.println("[StrideMerchant] Purchase failed during credit spend: " + unlockId);
            return false;
        }

        if (unlock.isOneTime()) {
            profile.addUnlock(unlockId);
        }

        System.out.println("[StrideMerchant] Purchase successful: " + unlock.getDisplayName());
        System.out.println("[StrideMerchant] Quantity: " + unlock.getQuantity());
        System.out.println("[StrideMerchant] Purchase type: " + unlock.getPurchaseType());
        System.out.println("[StrideMerchant] Remaining credits: " + profile.getTotalCredits());

        return true;
    }
}