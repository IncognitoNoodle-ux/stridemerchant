package com.step2craft.shop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ShopCatalogLoader {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final String CONFIG_FOLDER_NAME = "step2craft";
    private static final String SHOP_ITEMS_FILE_NAME = "shop_items.json";

    public static List<UnlockDefinition> loadFromConfig() {
        Path configPath = getShopCatalogPath();

        if (!Files.exists(configPath)) {
            System.out.println("[Step2Craft] Shop catalog JSON not found: " + configPath);
            return List.of();
        }

        try (Reader reader = Files.newBufferedReader(configPath)) {
            ShopCatalogJson catalogJson = GSON.fromJson(reader, ShopCatalogJson.class);

            if (catalogJson == null || catalogJson.getItems() == null || catalogJson.getItems().isEmpty()) {
                System.out.println("[Step2Craft] Shop catalog JSON was empty: " + configPath);
                return List.of();
            }

            List<UnlockDefinition> definitions = new ArrayList<>();

            for (ShopCatalogJson.ShopItemJson itemJson : catalogJson.getItems()) {
                try {
                    UnlockDefinition definition = itemJson.toUnlockDefinition();

                    if (isValid(definition)) {
                        definitions.add(definition);
                    } else {
                        System.out.println("[Step2Craft] Skipped invalid JSON shop item: " + definition);
                    }
                } catch (Exception exception) {
                    System.out.println("[Step2Craft] Failed to parse JSON shop item.");
                    exception.printStackTrace();
                }
            }

            System.out.println("[Step2Craft] Loaded JSON shop catalog. Items: " + definitions.size());
            return definitions;
        } catch (IOException exception) {
            System.out.println("[Step2Craft] Failed to read shop catalog JSON: " + configPath);
            exception.printStackTrace();
            return List.of();
        } catch (Exception exception) {
            System.out.println("[Step2Craft] Failed to load shop catalog JSON: " + configPath);
            exception.printStackTrace();
            return List.of();
        }
    }

    public static void createDefaultCatalogIfMissing(Collection<UnlockDefinition> defaultDefinitions) {
        Path configPath = getShopCatalogPath();

        if (Files.exists(configPath)) {
            return;
        }

        try {
            Files.createDirectories(configPath.getParent());

            JsonObject root = new JsonObject();
            JsonArray items = new JsonArray();

            for (UnlockDefinition definition : defaultDefinitions) {
                if (!isValid(definition)) {
                    continue;
                }

                JsonObject item = new JsonObject();
                item.addProperty("id", definition.getId());
                item.addProperty("displayName", definition.getDisplayName());
                item.addProperty("itemId", definition.getItemId());
                item.addProperty("cost", definition.getCost());
                item.addProperty("quantity", definition.getQuantity());
                item.addProperty("category", definition.getCategory().name());
                item.addProperty("priceClass", definition.getPriceClass().name());
                item.addProperty("purchaseType", definition.getPurchaseType().name());

                items.add(item);
            }

            root.add("items", items);

            try (Writer writer = Files.newBufferedWriter(configPath)) {
                GSON.toJson(root, writer);
            }

            System.out.println("[Step2Craft] Created default shop catalog JSON: " + configPath);
            System.out.println("[Step2Craft] Default JSON shop items written: " + items.size());
        } catch (IOException exception) {
            System.out.println("[Step2Craft] Failed to create default shop catalog JSON: " + configPath);
            exception.printStackTrace();
        } catch (Exception exception) {
            System.out.println("[Step2Craft] Unexpected error while creating default shop catalog JSON: " + configPath);
            exception.printStackTrace();
        }
    }

    public static Path getShopCatalogPath() {
        return FabricLoader.getInstance()
                .getConfigDir()
                .resolve(CONFIG_FOLDER_NAME)
                .resolve(SHOP_ITEMS_FILE_NAME);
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