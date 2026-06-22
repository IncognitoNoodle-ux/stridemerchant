package com.stridemerchant.profile;

import java.io.File;

public class ProfileFileManager {

    public static File getProfileFile() {

        String appData = System.getenv("APPDATA");

        File directory = new File(appData, "StrideMerchant");

        if (!directory.exists()) {
            directory.mkdirs();
        }

        return new File(directory, "profile.json");
    }
}