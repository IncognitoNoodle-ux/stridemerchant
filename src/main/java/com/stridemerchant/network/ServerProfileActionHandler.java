package com.stridemerchant.network;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.profile.PlayerCreditProfileManager;
import net.minecraft.server.level.ServerPlayer;

public final class ServerProfileActionHandler {

    private ServerProfileActionHandler() {
    }

    public static void handle(ServerPlayer player, ProfileActionPayload payload) {

        if (player == null || payload == null || payload.action() == null) {
            return;
        }

        GlobalCreditProfile profile =
                PlayerCreditProfileManager.getProfile(player);

        switch (payload.action()) {
            case ADD_STEPS -> profile.addSteps(payload.amount());
            case UNDO_STEPS -> profile.undoSteps(payload.amount());
            case RESET_PROFILE -> profile.resetProgress();
            case COMPLETE_TUTORIAL -> profile.setTutorialShown(true);
        }

        PlayerCreditProfileManager.saveProfile(player);
        ServerProfileSyncSender.sendProfile(player);
    }
}