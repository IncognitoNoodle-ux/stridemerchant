package com.stridemerchant.client.mixin;

import com.stridemerchant.client.ClientProfileCache;
import com.stridemerchant.client.StrideMerchantShopCounterScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {

    protected OptionsScreenMixin(Component title) {
        super(title);
    }

    @Inject(at = @At("TAIL"), method = "repositionElements")
    private void addStrideMerchantButton(CallbackInfo ci) {
        System.out.println("[StrideMerchant] OptionsScreenMixin firing! width=" + this.width + " height=" + this.height);
        int buttonWidth = 150;
        // Try left of Done (which is at width/2-100 to width/2+100)
        // If that goes off-screen, try right of Done, then fall back to centered
        int leftX  = this.width / 2 - 100 - 5 - buttonWidth;
        int rightX = this.width / 2 + 105;
        int x;
        if (leftX >= 0) {
            x = leftX;
        } else if (rightX + buttonWidth <= this.width) {
            x = rightX;
        } else {
            x = this.width / 2 - buttonWidth / 2;
        }

        addRenderableWidget(Button.builder(
                Component.translatable("gui.stridemerchant.options_button"),
                b -> Minecraft.getInstance().setScreenAndShow(
                        new StrideMerchantShopCounterScreen(ClientProfileCache.getProfile())
                )
        ).bounds(x, this.height - 27, buttonWidth, 20).build());
    }
}
