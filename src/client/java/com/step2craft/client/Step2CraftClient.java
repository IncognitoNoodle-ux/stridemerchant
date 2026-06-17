package com.step2craft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public class Step2CraftClient implements ClientModInitializer {

	private static boolean periodWasDown = false;

	@Override
	public void onInitializeClient() {
		System.out.println("[Step2Craft] Client initialized.");

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client == null || client.getWindow() == null) {
				return;
			}

			long windowHandle = client.getWindow().handle();


			boolean periodIsDown = GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_PERIOD) == GLFW.GLFW_PRESS;

			if (periodIsDown && !periodWasDown) {
				System.out.println("[Step2Craft] Period key pressed.");
			}

			periodWasDown = periodIsDown;
		});
	}
}