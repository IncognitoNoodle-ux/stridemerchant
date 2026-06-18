package com.step2craft.client;

import com.step2craft.profile.GlobalCreditProfile;
import com.step2craft.shop.UnlockDefinition;
import com.step2craft.shop.UnlockRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class Step2CraftShopScreen extends Screen {

    private final List<UnlockDefinition> availableUnlocks;

    public Step2CraftShopScreen(GlobalCreditProfile profile) {
        super(Component.literal("Step2Craft Shop"));
        this.availableUnlocks = UnlockRegistry.getAvailableFor(profile);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int x = 40;
        int y = 40;

        graphics.text(this.font, Component.literal("Step2Craft Shop"), x, y, 0xFFFFFFFF, false);

        y += 24;

        if (availableUnlocks.isEmpty()) {
            graphics.text(this.font, Component.literal("No available unlocks."), x, y, 0xFFAAAAAA, false);
            return;
        }

        for (UnlockDefinition unlock : availableUnlocks) {
            ItemStack iconStack;

            try {
                var id = net.minecraft.resources.Identifier.parse(unlock.getItemId());

                var reference = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id);

                if (reference.isPresent()) {
                    iconStack = new ItemStack(reference.get().value());
                } else {
                    iconStack = net.minecraft.world.item.Items.BARRIER.getDefaultInstance();
                }

            } catch (Exception e) {
                iconStack = net.minecraft.world.item.Items.BARRIER.getDefaultInstance();
            }

            graphics.item(iconStack, x, y);

            graphics.text(
                    this.font,
                    Component.literal(unlock.getDisplayName()),
                    x + 24,
                    y + 2,
                    0xFFFFFFFF,
                    false
            );

            graphics.text(
                    this.font,
                    Component.literal("Cost: " + unlock.getCost()),
                    x + 24,
                    y + 12,
                    0xFFAAAAAA,
                    false
            );

            y += 28;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}