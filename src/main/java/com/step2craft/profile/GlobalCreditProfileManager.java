package com.step2craft.profile;

public class GlobalCreditProfileManager {

    private static GlobalCreditProfile profile;

    public static GlobalCreditProfile loadProfile() {

        if (profile == null) {
            profile = GlobalCreditProfileStorage.load();

            System.out.println("[Step2Craft] Profile loaded.");
            System.out.println("[Step2Craft] Total Credits: " + profile.getTotalCredits());
            System.out.println("[Step2Craft] Lifetime Steps: " + profile.getLifetimeSteps());
        }

        return profile;
    }

    public static void saveProfile() {

        if (profile != null) {
            GlobalCreditProfileStorage.save(profile);
        }
    }

    public static GlobalCreditProfile getProfile() {
        return loadProfile();
    }
}