package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.profile.GlobalCreditProfileManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class StrideMerchantClient implements ClientModInitializer {

	private static KeyMapping openShopKey;

	@Override
	public void onInitializeClient() {

		System.out.println("[StrideMerchant] Client initialized!");

		openShopKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"key.stridemerchant.open_shop",
						GLFW.GLFW_KEY_PERIOD,
						KeyMapping.Category.MISC
				)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {

			if (client.player == null) {
				return;
			}

			while (openShopKey.consumeClick()) {

				System.out.println("[StrideMerchant] Open Shop key pressed");

				GlobalCreditProfile profile =
						GlobalCreditProfileManager.loadProfile();

				client.setScreenAndShow(
						new StrideMerchantShopCounterScreen(profile)
				);
			}
		});
	}
}