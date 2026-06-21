package com.stridemerchant.profile;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileReader;
import java.io.FileWriter;

public class GlobalCreditProfileStorage {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    public static GlobalCreditProfile load() {

        try {

            var file = ProfileFileManager.getProfileFile();

            if (!file.exists()) {
                return new GlobalCreditProfile();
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

    public static void save(GlobalCreditProfile profile) {

        try {

            var file = ProfileFileManager.getProfileFile();

            try (FileWriter writer = new FileWriter(file)) {
                GSON.toJson(profile, writer);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}