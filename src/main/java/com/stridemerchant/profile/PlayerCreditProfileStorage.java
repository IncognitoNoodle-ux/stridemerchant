package com.stridemerchant.profile;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.UUID;

public class PlayerCreditProfileStorage {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    public static GlobalCreditProfile load(UUID playerUuid) {

        try {

            File file = ProfileFileManager.getPlayerProfileFile(playerUuid);

            if (!file.exists()) {
                return createProfileForNewPlayer(playerUuid);
            }

            try (FileReader reader = new FileReader(file)) {

                GlobalCreditProfile profile =
                        GSON.fromJson(reader, GlobalCreditProfile.class);

                if (profile == null) {
                    return new GlobalCreditProfile();
                }

                return profile;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new GlobalCreditProfile();
        }
    }

    public static void save(UUID playerUuid, GlobalCreditProfile profile) {

        try {

            File file = ProfileFileManager.getPlayerProfileFile(playerUuid);

            try (FileWriter writer = new FileWriter(file)) {
                GSON.toJson(profile, writer);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static GlobalCreditProfile createProfileForNewPlayer(UUID playerUuid) {

        if (shouldMigrateLegacyProfile()) {
            return migrateLegacyProfile(playerUuid);
        }

        GlobalCreditProfile profile = new GlobalCreditProfile();
        save(playerUuid, profile);

        System.out.println("[StrideMerchant] Created new player profile: " + playerUuid);

        return profile;
    }

    private static boolean shouldMigrateLegacyProfile() {

        File legacyFile = ProfileFileManager.getLegacyProfileFile();

        if (!legacyFile.exists()) {
            return false;
        }

        File profilesDirectory = ProfileFileManager.getProfilesDirectory();
        File[] existingProfiles = profilesDirectory.listFiles(
                (directory, name) -> name.endsWith(".json")
        );

        return existingProfiles == null || existingProfiles.length == 0;
    }

    private static GlobalCreditProfile migrateLegacyProfile(UUID playerUuid) {

        try {

            File legacyFile = ProfileFileManager.getLegacyProfileFile();

            try (FileReader reader = new FileReader(legacyFile)) {

                GlobalCreditProfile migratedProfile =
                        GSON.fromJson(reader, GlobalCreditProfile.class);

                if (migratedProfile == null) {
                    migratedProfile = new GlobalCreditProfile();
                }

                save(playerUuid, migratedProfile);

                System.out.println("[StrideMerchant] Migrated legacy profile.json to player profile: " + playerUuid);

                return migratedProfile;
            }

        } catch (Exception e) {
            e.printStackTrace();

            GlobalCreditProfile profile = new GlobalCreditProfile();
            save(playerUuid, profile);
            return profile;
        }
    }
}