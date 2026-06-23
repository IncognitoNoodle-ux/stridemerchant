package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.profile.GlobalCreditProfileManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class StrideMerchantClient implements ClientModInitializer {

	private static final Identifier TUTORIAL_HUD_ID =
			Identifier.parse("stridemerchant:tutorial_hint");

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

		HudElementRegistry.attachElementAfter(
				VanillaHudElements.HOTBAR,
				TUTORIAL_HUD_ID,
				new StrideMerchantTutorialHud()
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {

			if (client.player == null) {
				return;
			}

			while (openShopKey.consumeClick()) {

				System.out.println("[StrideMerchant] Open Shop key pressed");

				GlobalCreditProfile profile =
						GlobalCreditProfileManager.loadProfile();

				if (!profile.isTutorialShown()) {
					profile.setTutorialShown(true);
					GlobalCreditProfileManager.saveProfile();

					System.out.println(
							"[StrideMerchant] Tutorial completed."
					);
				}

				client.setScreenAndShow(
						new StrideMerchantShopCounterScreen(profile)
				);
			}
		});
	}
}