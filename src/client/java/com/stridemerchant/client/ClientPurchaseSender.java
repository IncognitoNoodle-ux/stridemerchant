package com.stridemerchant.client;

import com.stridemerchant.network.BuyUnlockPayload;
import com.stridemerchant.shop.UnlockDefinition;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientPurchaseSender {

    private ClientPurchaseSender() {
    }

    public static void sendBuyUnlock(UnlockDefinition unlock) {
        if (unlock == null) {
            return;
        }

        ClientPlayNetworking.send(new BuyUnlockPayload(unlock.getId()));
    }
}