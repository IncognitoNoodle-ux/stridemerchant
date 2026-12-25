package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;

public class StrideMerchantClient implements ClientModInitializer {

	private static final Identifier TUTORIAL_HUD_ID =
			Identifier.parse("stridemerchant:tutorial_hint");

	private static KeyMapping openShopKey;

	@Override
	public void onInitializeClient() {

		System.out.println("[StrideMerchant] Client initialized!");

		ClientProfileSyncReceiver.register();

		openShopKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"key.stridemerchant.open_shop",
						InputConstants.KEY_PERIOD,
						KeyMapping.Category.MISC
				)
		);

		HudElementRegistry.attachElementAfter(
				VanillaHudElements.HOTBAR,
				TUTORIAL_HUD_ID,
				new StrideMerchantTutorialHud()
		);

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (!(screen instanceof OptionsScreen)) return;
			int buttonWidth = 150;
			int leftX = scaledWidth / 2 - 100 - 5 - buttonWidth;
			int rightX = scaledWidth / 2 + 105;
			int x = leftX >= 0 ? leftX : (rightX + buttonWidth <= scaledWidth ? rightX : scaledWidth / 2 - buttonWidth / 2);
			System.out.println("[StrideMerchant] Adding Options button at x=" + x + " y=" + (scaledHeight - 27) + " w=" + scaledWidth + " h=" + scaledHeight);
			Screens.getWidgets(screen).add(Button.builder(
					Component.translatable("gui.stridemerchant.options_button"),
					b -> client.setScreenAndShow(new StrideMerchantShopCounterScreen(ClientProfileCache.getProfile()))
			).bounds(x, scaledHeight - 27, buttonWidth, 20).build());
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {

			if (client.player == null) {
				ClientProfileCache.clear();
				return;
			}

			while (openShopKey.consumeClick()) {

				System.out.println("[StrideMerchant] Open Shop key pressed");

				GlobalCreditProfile profile =
						ClientProfileCache.getProfile();

				if (!profile.isTutorialShown()) {
					profile.setTutorialShown(true);
					ClientProfileActionSender.sendCompleteTutorial();

					System.out.println("[StrideMerchant] Tutorial completed.");
				}

				client.setScreenAndShow(
						new StrideMerchantShopCounterScreen(profile)
				);
			}
		});
	}
}