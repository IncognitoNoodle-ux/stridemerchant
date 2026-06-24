package com.stridemerchant;

import com.stridemerchant.network.BuyUnlockPayload;
import com.stridemerchant.network.ProfileActionPayload;
import com.stridemerchant.network.ServerProfileActionHandler;
import com.stridemerchant.network.ServerProfileSyncSender;
import com.stridemerchant.network.ServerPurchaseHandler;
import com.stridemerchant.network.SyncProfilePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class StrideMerchant implements ModInitializer {

	public static final String MOD_ID = "stridemerchant";

	@Override
	public void onInitialize() {
		System.out.println("[StrideMerchant] Mod initialized!");

		PayloadTypeRegistry.serverboundPlay().register(BuyUnlockPayload.TYPE, BuyUnlockPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ProfileActionPayload.TYPE, ProfileActionPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SyncProfilePayload.TYPE, SyncProfilePayload.CODEC);

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
				server.execute(() ->
						ServerProfileSyncSender.sendProfile(handler.player)
				)
		);

		ServerPlayNetworking.registerGlobalReceiver(BuyUnlockPayload.TYPE, (payload, context) -> {
			context.server().execute(() -> {
				ServerPurchaseHandler.handleBuyUnlock(context.player(), payload.unlockId());
				ServerProfileSyncSender.sendProfile(context.player());
			});
		});

		ServerPlayNetworking.registerGlobalReceiver(ProfileActionPayload.TYPE, (payload, context) -> {
			context.server().execute(() ->
					ServerProfileActionHandler.handle(context.player(), payload)
			);
		});
	}
}