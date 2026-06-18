package com.step2craft.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.step2craft.profile.GlobalCreditProfile;
import com.step2craft.profile.GlobalCreditProfileManager;
import com.step2craft.shop.UnlockDefinition;
import com.step2craft.shop.UnlockRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class Step2CraftClient implements ClientModInitializer {

	private static boolean periodWasDown = false;

	private static KeyMapping step2CraftTestKey;

	@Override
	public void onInitializeClient() {
		System.out.println("[Step2Craft] Client initialized.");

		GlobalCreditProfileManager.loadProfile();

		step2CraftTestKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.step2craft.test",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_PERIOD,
				KeyMapping.Category.MISC
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client == null || client.getWindow() == null) {
				return;
			}

			long windowHandle = client.getWindow().handle();

			boolean periodIsDown =
					GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_PERIOD) == GLFW.GLFW_PRESS;

			if (periodIsDown && !periodWasDown) {
				System.out.println("[Step2Craft] Period key pressed.");
				applyTemporaryPurchaseValidationTest();
			}

			periodWasDown = periodIsDown;

			while (step2CraftTestKey.consumeClick()) {
				System.out.println("[Step2Craft] Configurable keybind pressed.");
			}
		});
	}

	private void applyTemporaryPurchaseValidationTest() {
		GlobalCreditProfile profile = GlobalCreditProfileManager.getProfile();

		System.out.println("[Step2Craft] === Purchase Validation Test Start ===");

		System.out.println("[Step2Craft] Lifetime Steps BEFORE: " + profile.getLifetimeSteps());
		System.out.println("[Step2Craft] Credits BEFORE: " + profile.getTotalCredits());
		System.out.println("[Step2Craft] Current Tier BEFORE: " + profile.getCurrentTier());
		System.out.println("[Step2Craft] Categories BEFORE:");
		System.out.println(profile.getUnlockedShopCategories());

		System.out.println("[Step2Craft] Available Shop Unlocks BEFORE:");
		printAvailableShopUnlocks(profile);

		System.out.println("[Step2Craft] Test 1: Cobblestone purchase should succeed at STONE tier.");
		boolean cobblestoneResult = UnlockRegistry.purchaseAvailableUnlock(
				profile,
				"stone_cobblestone"
		);
		System.out.println("[Step2Craft] Cobblestone purchase result: " + cobblestoneResult);

		System.out.println("[Step2Craft] Test 2: Moss Block purchase should fail before IRON tier if IRON is locked.");
		boolean mossBeforeIronResult = UnlockRegistry.purchaseAvailableUnlock(
				profile,
				"iron_moss_block"
		);
		System.out.println("[Step2Craft] Moss Block before IRON result: " + mossBeforeIronResult);

		System.out.println("[Step2Craft] Applying +1000 temporary steps.");
		profile.addSteps(1_000);

		System.out.println("[Step2Craft] Lifetime Steps AFTER steps: " + profile.getLifetimeSteps());
		System.out.println("[Step2Craft] Credits AFTER steps: " + profile.getTotalCredits());
		System.out.println("[Step2Craft] Current Tier AFTER steps: " + profile.getCurrentTier());
		System.out.println("[Step2Craft] Categories AFTER steps:");
		System.out.println(profile.getUnlockedShopCategories());

		System.out.println("[Step2Craft] Available Shop Unlocks AFTER steps:");
		printAvailableShopUnlocks(profile);

		System.out.println("[Step2Craft] Test 3: Moss Block purchase should succeed after IRON unlock.");
		boolean mossAfterIronResult = UnlockRegistry.purchaseAvailableUnlock(
				profile,
				"iron_moss_block"
		);
		System.out.println("[Step2Craft] Moss Block after IRON result: " + mossAfterIronResult);

		System.out.println("[Step2Craft] Test 4: Duplicate Moss Block purchase should fail.");
		boolean duplicateMossResult = UnlockRegistry.purchaseAvailableUnlock(
				profile,
				"iron_moss_block"
		);
		System.out.println("[Step2Craft] Duplicate Moss Block result: " + duplicateMossResult);

		System.out.println("[Step2Craft] Test 5: Nonexistent unlock purchase should fail.");
		boolean nonexistentResult = UnlockRegistry.purchaseAvailableUnlock(
				profile,
				"fake_unlock_id"
		);
		System.out.println("[Step2Craft] Nonexistent unlock result: " + nonexistentResult);

		GlobalCreditProfileManager.saveProfile();

		System.out.println("[Step2Craft] Credits FINAL: " + profile.getTotalCredits());
		System.out.println("[Step2Craft] Owned Unlock IDs FINAL:");
		System.out.println(profile.getOwnedUnlockIds());
		System.out.println("[Step2Craft] === Purchase Validation Test End ===");
	}

	private void printAvailableShopUnlocks(GlobalCreditProfile profile) {
		for (UnlockDefinition unlock : UnlockRegistry.getAvailableFor(profile)) {
			System.out.println("[Step2Craft] - " + unlock.getDisplayName()
					+ " | Item: " + unlock.getItemId()
					+ " | Cost: " + unlock.getCost()
					+ " | Category: " + unlock.getCategory()
					+ " | Category ID: " + unlock.getCategory().getId()
					+ " | Price Class: " + unlock.getPriceClass());
		}
	}
}