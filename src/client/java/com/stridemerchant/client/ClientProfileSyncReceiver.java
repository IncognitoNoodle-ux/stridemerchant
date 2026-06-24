package com.stridemerchant.client;

import com.stridemerchant.network.SyncProfilePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientProfileSyncReceiver {

    private ClientProfileSyncReceiver() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(SyncProfilePayload.TYPE, (payload, context) -> {
            context.client().execute(() ->
                    ClientProfileCache.applySync(payload)
            );
        });
    }
}