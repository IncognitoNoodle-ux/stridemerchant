package com.stridemerchant;

import com.stridemerchant.profile.GlobalCreditProfileManager;
import net.fabricmc.api.ModInitializer;

public class StrideMerchant implements ModInitializer {

	public static final String MOD_ID = "stridemerchant";

	@Override
	public void onInitialize() {
		System.out.println("[StrideMerchant] Mod initialized!");
		GlobalCreditProfileManager.loadProfile();
	}
}