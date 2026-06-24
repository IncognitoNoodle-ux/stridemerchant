package com.stridemerchant.profile;

import java.io.File;
import java.util.UUID;

public class ProfileFileManager {

    public static File getProfileDirectory() {

        String appData = System.getenv("APPDATA");

        File directory = new File(appData, "StrideMerchant");

        if (!directory.exists()) {
            directory.mkdirs();
        }

        return directory;
    }

    public static File getProfilesDirectory() {

        File profilesDirectory = new File(getProfileDirectory(), "profiles");

        if (!profilesDirectory.exists()) {
            profilesDirectory.mkdirs();
        }

        return profilesDirectory;
    }

    public static File getLegacyProfileFile() {
        return new File(getProfileDirectory(), "profile.json");
    }

    public static File getPlayerProfileFile(UUID playerUuid) {
        return new File(getProfilesDirectory(), playerUuid + ".json");
    }

    public static File getProfileFile() {
        return getLegacyProfileFile();
    }
}