package com.stridemerchant;

import com.stridemerchant.network.BuyUnlockPayload;
import com.stridemerchant.network.ServerPurchaseHandler;
import com.stridemerchant.profile.GlobalCreditProfileManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class StrideMerchant implements ModInitializer {

	public static final String MOD_ID = "stridemerchant";

	@Override
	public void onInitialize() {
		System.out.println("[StrideMerchant] Mod initialized!");

		GlobalCreditProfileManager.loadProfile();

		PayloadTypeRegistry.serverboundPlay().register(BuyUnlockPayload.TYPE, BuyUnlockPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(BuyUnlockPayload.TYPE, (payload, context) -> {
			context.server().execute(() ->
					ServerPurchaseHandler.handleBuyUnlock(context.player(), payload.unlockId())
			);
		});
	}
}