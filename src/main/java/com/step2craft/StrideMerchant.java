package com.step2craft;

import com.step2craft.profile.GlobalCreditProfileManager;
import net.fabricmc.api.ModInitializer;

public class StrideMerchant implements ModInitializer {

	public static final String MOD_ID = "step2craft";

	@Override
	public void onInitialize() {
		System.out.println("[Step2Craft] Mod initialized!");
		GlobalCreditProfileManager.loadProfile();
	}
}