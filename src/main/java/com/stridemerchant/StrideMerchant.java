package com.stridemerchant;

import com.stridemerchant.network.BuyUnlockPayload;
import com.stridemerchant.network.ServerProfileSyncSender;
import com.stridemerchant.network.ServerPurchaseHandler;
import com.stridemerchant.network.SyncProfilePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class StrideMerchant implements ModInitializer {

	public static final String MOD_ID = "stridemerchant";

	@Override
	public void onInitialize() {
		System.out.println("[StrideMerchant] Mod initialized!");

		PayloadTypeRegistry.serverboundPlay().register(BuyUnlockPayload.TYPE, BuyUnlockPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SyncProfilePayload.TYPE, SyncProfilePayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(BuyUnlockPayload.TYPE, (payload, context) -> {
			context.server().execute(() -> {
				ServerPurchaseHandler.handleBuyUnlock(context.player(), payload.unlockId());
				ServerProfileSyncSender.sendProfile(context.player());
			});
		});
	}
}