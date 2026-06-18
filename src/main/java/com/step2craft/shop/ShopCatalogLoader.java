package com.step2craft.shop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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

        if (definition.getCategory() == null) {
            return false;
        }

        return definition.getPriceClass() != null;
    }
}