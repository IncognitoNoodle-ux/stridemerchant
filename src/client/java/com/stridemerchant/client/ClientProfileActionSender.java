package com.stridemerchant.client;

import com.stridemerchant.network.ProfileActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientProfileActionSender {

    private ClientProfileActionSender() {
    }

    public static void sendAddSteps(long steps) {
        ClientPlayNetworking.send(
                new ProfileActionPayload(ProfileActionPayload.Action.ADD_STEPS, steps)
        );
    }

    public static void sendUndoSteps(long steps) {
        ClientPlayNetworking.send(
                new ProfileActionPayload(ProfileActionPayload.Action.UNDO_STEPS, steps)
        );
    }

    public static void sendResetProfile() {
        ClientPlayNetworking.send(
                new ProfileActionPayload(ProfileActionPayload.Action.RESET_PROFILE, 0)
        );
    }

    public static void sendCompleteTutorial() {
        ClientPlayNetworking.send(
                new ProfileActionPayload(ProfileActionPayload.Action.COMPLETE_TUTORIAL, 0)
        );
    }
}