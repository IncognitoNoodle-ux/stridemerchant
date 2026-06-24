package com.stridemerchant.client;

import com.stridemerchant.network.SyncProfilePayload;
import com.stridemerchant.profile.GlobalCreditProfile;

public final class ClientProfileCache {

    private static GlobalCreditProfile profile;

    private ClientProfileCache() {
    }

    public static GlobalCreditProfile getProfile() {

        if (profile == null) {
            profile = new GlobalCreditProfile();
        }

        return profile;
    }

    public static void applySync(SyncProfilePayload payload) {

        GlobalCreditProfile syncedProfile = new GlobalCreditProfile();

        syncedProfile.setTutorialShown(payload.tutorialShown());

        syncedProfile.resetProgress();
        syncedProfile.setTutorialShown(payload.tutorialShown());

        syncedProfile.addSteps(payload.lifetimeSteps());

        long currentCredits = syncedProfile.getTotalCredits();
        long targetCredits = payload.totalCredits();

        if (targetCredits > currentCredits) {
            syncedProfile.addCredits(targetCredits - currentCredits);
        } else if (targetCredits < currentCredits) {
            syncedProfile.spendCredits(currentCredits - targetCredits);
        }

        for (String unlockId : payload.ownedUnlockIds()) {
            syncedProfile.addUnlock(unlockId);
        }

        profile = syncedProfile;

        System.out.println("[StrideMerchant] Client profile synced.");
    }

    public static boolean hasProfile() {
        return profile != null;
    }

    public static void clear() {
        profile = null;
    }
}