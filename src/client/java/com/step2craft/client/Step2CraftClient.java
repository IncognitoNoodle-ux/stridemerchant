package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import com.step2craft.profile.GlobalCreditProfileManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class Step2CraftClient implements ClientModInitializer {

	private static KeyMapping openShopKey;

	@Override
	public void onInitializeClient() {

		System.out.println("[Step2Craft] Client initialized!");

		openShopKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"key.step2craft.open_shop",
						GLFW.GLFW_KEY_PERIOD,
						KeyMapping.Category.MISC
				)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {

			if (client.player == null) {
				return;
			}

			while (openShopKey.consumeClick()) {

				System.out.println("[Step2Craft] Open Shop key pressed");

				GlobalCreditProfile profile =
						GlobalCreditProfileManager.loadProfile();

				client.setScreenAndShow(
						new Step2CraftPlayerDashboardScreen(profile)
				);
			}
		});
	}
}