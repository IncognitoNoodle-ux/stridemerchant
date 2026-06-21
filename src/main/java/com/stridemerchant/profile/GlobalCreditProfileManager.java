package com.stridemerchant.profile;

public class GlobalCreditProfileManager {

    private static GlobalCreditProfile profile;

    public static GlobalCreditProfile loadProfile() {

        if (profile == null) {
            profile = GlobalCreditProfileStorage.load();

            System.out.println("[Step2Craft] Profile loaded.");
            System.out.println("[Step2Craft] Total Credits: " + profile.getTotalCredits());
            System.out.println("[Step2Craft] Lifetime Steps: " + profile.getLifetimeSteps());
            System.out.println("[Step2Craft] Current Tier: " + profile.getCurrentTier());
            System.out.println("[Step2Craft] Unlocked Shop Categories: " + profile.getUnlockedShopCategories());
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