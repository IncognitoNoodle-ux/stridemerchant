package com.stridemerchant.profile;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerCreditProfileManager {

    private static final Map<UUID, GlobalCreditProfile> profiles = new HashMap<>();

    public static GlobalCreditProfile loadProfile(ServerPlayer player) {
        return loadProfile(player.getUUID());
    }

    public static GlobalCreditProfile loadProfile(UUID playerUuid) {

        GlobalCreditProfile profile = profiles.get(playerUuid);

        if (profile == null) {
            profile = PlayerCreditProfileStorage.load(playerUuid);
            profiles.put(playerUuid, profile);

            System.out.println("[StrideMerchant] Player profile loaded: " + playerUuid);
            System.out.println("[StrideMerchant] Total Credits: " + profile.getTotalCredits());
            System.out.println("[StrideMerchant] Lifetime Steps: " + profile.getLifetimeSteps());
            System.out.println("[StrideMerchant] Current Tier: " + profile.getCurrentTier());
            System.out.println("[StrideMerchant] Unlocked Shop Categories: " + profile.getUnlockedShopCategories());
        }

        return profile;
    }

    public static GlobalCreditProfile getProfile(ServerPlayer player) {
        return loadProfile(player);
    }

    public static GlobalCreditProfile getProfile(UUID playerUuid) {
        return loadProfile(playerUuid);
    }

    public static void saveProfile(ServerPlayer player) {
        saveProfile(player.getUUID());
    }

    public static void saveProfile(UUID playerUuid) {

        GlobalCreditProfile profile = profiles.get(playerUuid);

        if (profile != null) {
            PlayerCreditProfileStorage.save(playerUuid, profile);
        }
    }

    public static void unloadProfile(ServerPlayer player) {
        saveProfile(player);
        profiles.remove(player.getUUID());
    }
}