package com.stridemerchant.network;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.profile.PlayerCreditProfileManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class ServerProfileSyncSender {

    private ServerProfileSyncSender() {
    }

    public static void sendProfile(ServerPlayer player) {

        if (player == null) {
            return;
        }

        GlobalCreditProfile profile =
                PlayerCreditProfileManager.getProfile(player);

        ServerPlayNetworking.send(player, new SyncProfilePayload(profile));
    }
}