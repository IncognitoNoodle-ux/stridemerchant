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
				applyTemporaryStepTest();
			}

			periodWasDown = periodIsDown;

			while (step2CraftTestKey.consumeClick()) {
				System.out.println("[Step2Craft] Configurable keybind pressed.");
			}
		});
	}

	private void applyTemporaryStepTest() {
		GlobalCreditProfile profile = GlobalCreditProfileManager.getProfile();

		System.out.println("[Step2Craft] Available Shop Unlocks BEFORE steps:");
		printAvailableShopUnlocks(profile);

		profile.addSteps(1_000);
		GlobalCreditProfileManager.saveProfile();

		System.out.println("[Step2Craft] Temporary step test applied.");
		System.out.println("[Step2Craft] Lifetime Steps: " + profile.getLifetimeSteps());
		System.out.println("[Step2Craft] Current Tier: " + profile.getCurrentTier());
		System.out.println("[Step2Craft] Unlocked Shop Categories:");
		System.out.println(profile.getUnlockedShopCategories());

		System.out.println("[Step2Craft] Available Shop Unlocks AFTER steps:");
		printAvailableShopUnlocks(profile);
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