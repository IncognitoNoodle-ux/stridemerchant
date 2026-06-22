package com.stridemerchant.profile;

public class GlobalCreditProfileManager {

    private static GlobalCreditProfile profile;

    public static GlobalCreditProfile loadProfile() {

        if (profile == null) {
            profile = GlobalCreditProfileStorage.load();

            System.out.println("[StrideMerchant] Profile loaded.");
            System.out.println("[StrideMerchant] Total Credits: " + profile.getTotalCredits());
            System.out.println("[StrideMerchant] Lifetime Steps: " + profile.getLifetimeSteps());
            System.out.println("[StrideMerchant] Current Tier: " + profile.getCurrentTier());
            System.out.println("[StrideMerchant] Unlocked Shop Categories: " + profile.getUnlockedShopCategories());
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