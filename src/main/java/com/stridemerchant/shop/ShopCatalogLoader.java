package com.stridemerchant.shop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ShopCatalogLoader {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final String[] SHOP_RESOURCE_PATHS = {
            "data/stridemerchant/shop/stone_shop.json",
            "data/stridemerchant/shop/iron_shop.json",
            "data/stridemerchant/shop/diamond_shop.json",
            "data/stridemerchant/shop/netherite_shop.json",
            "data/stridemerchant/shop/ender_shop.json"
    };

    public static List<UnlockDefinition> loadFromConfig() {
        List<UnlockDefinition> definitions = new ArrayList<>();

        for (String resourcePath : SHOP_RESOURCE_PATHS) {
            definitions.addAll(loadFromResource(resourcePath));
        }

        if (definitions.isEmpty()) {
            System.out.println("[StrideMerchant] No bundled JSON shop catalog items were loaded.");
        } else {
            System.out.println("[StrideMerchant] Loaded bundled JSON shop catalog. Items: " + definitions.size());
        }

        return definitions;
    }

    public static void createDefaultCatalogIfMissing(Collection<UnlockDefinition> defaultDefinitions) {
        System.out.println("[StrideMerchant] Bundled shop catalog is used. Config catalog creation skipped.");
    }

    private static List<UnlockDefinition> loadFromResource(String resourcePath) {
        try {
            var modContainer = FabricLoader.getInstance().getModContainer("stridemerchant");

            if (modContainer.isEmpty()) {
                System.out.println("[StrideMerchant] Could not find StrideMerchant mod container.");
                return List.of();
            }

            var resource = modContainer.get().findPath(resourcePath);

            if (resource.isEmpty()) {
                System.out.println("[StrideMerchant] Shop catalog file not found: " + resourcePath);
                return List.of();
            }

            try (Reader reader = new InputStreamReader(
                    java.nio.file.Files.newInputStream(resource.get()),
                    StandardCharsets.UTF_8
            )) {
                ShopCatalogJson catalogJson = GSON.fromJson(reader, ShopCatalogJson.class);

                if (catalogJson == null || catalogJson.getItems() == null || catalogJson.getItems().isEmpty()) {
                    System.out.println("[StrideMerchant] Shop catalog JSON was empty: " + resourcePath);
                    return List.of();
                }

                List<UnlockDefinition> definitions = new ArrayList<>();

                for (ShopCatalogJson.ShopItemJson itemJson : catalogJson.getItems()) {
                    try {
                        UnlockDefinition definition = itemJson.toUnlockDefinition();

                        if (isValid(definition)) {
                            definitions.add(definition);
                        } else {
                            System.out.println("[StrideMerchant] Skipped invalid JSON shop item from " + resourcePath + ": " + definition);
                        }
                    } catch (Exception exception) {
                        System.out.println("[StrideMerchant] Failed to parse JSON shop item from " + resourcePath);
                        exception.printStackTrace();
                    }
                }

                System.out.println("[StrideMerchant] Loaded shop catalog file: " + resourcePath + " Items: " + definitions.size());
                return definitions;
            }
        } catch (IOException exception) {
            System.out.println("[StrideMerchant] Failed to read bundled shop catalog JSON: " + resourcePath);
            exception.printStackTrace();
            return List.of();
        } catch (Exception exception) {
            System.out.println("[StrideMerchant] Failed to load bundled shop catalog JSON: " + resourcePath);
            exception.printStackTrace();
            return List.of();
        }
    }

    private static boolean isValid(UnlockDefinition definition) {
        if (definition == null) {
            return false;
        }

        if (definition.getId() == null || definition.getId().isBlank()) {
            return false;
        }

        if (definition.getDisplayName() == null || definition.getDisplayName().isBlank()) {
            return false;
        }

        if (definition.getItemId() == null || definition.getItemId().isBlank()) {
            return false;
        }

        if (definition.getCost() < 0) {
            return false;
        }

        if (definition.getQuantity() <= 0) {
            return false;
        }

        if (definition.getCategory() == null) {
            return false;
        }

        if (definition.getPriceClass() == null) {
            return false;
        }

        return definition.getPurchaseType() != null;
    }
}