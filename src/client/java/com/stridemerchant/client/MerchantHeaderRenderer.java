package com.stridemerchant.client;

import com.stridemerchant.profile.GlobalCreditProfile;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.text.NumberFormat;
import java.util.Locale;

public class MerchantHeaderRenderer {

    public static void drawMerchantIntro(
            GuiGraphicsExtractor graphics,
            Font font,
            MerchantLayout layout
    ) {
        int titleX = layout.imageX() + (int) (layout.imageWidth() * 0.130F);
        int titleY = layout.imageY() + (int) (layout.imageHeight() * 0.110F);

        graphics.pose().pushMatrix();
        graphics.pose().scale(1.25F);

        graphics.text(
                font,
                Component.translatable("gui.stridemerchant.merchant.title"),
                (int) (titleX / 1.5F),
                (int) (titleY / 1.5F),
                0xFF3B2A1A,
                false
        );

        graphics.pose().popMatrix();

        int descX = layout.imageX() + (int) (layout.imageWidth() * 0.075F);
        int descY = layout.imageY() + (int) (layout.imageHeight() * 0.695F);

        graphics.text(font, Component.translatable("gui.stridemerchant.merchant.welcome_1"), descX, descY, 0xFF3B2A1A, false);
        graphics.text(font, Component.translatable("gui.stridemerchant.merchant.welcome_2"), descX, descY + 14, 0xFF3B2A1A, false);
        graphics.text(font, Component.translatable("gui.stridemerchant.merchant.info_1"), descX, descY + 42, 0xFF3B2A1A, false);
        graphics.text(font, Component.translatable("gui.stridemerchant.merchant.info_2"), descX, descY + 56, 0xFF3B2A1A, false);
    }

    public static void drawStatusText(
            GuiGraphicsExtractor graphics,
            Font font,
            MerchantLayout layout,
            GlobalCreditProfile profile
    ) {
        String creditText = NumberFormat.getInstance(Locale.US).format(profile.getTotalCredits());
        String tierText = profile.getCurrentTier().name();

        graphics.text(
                font,
                Component.literal(creditText),
                layout.imageX() + (int) (layout.imageWidth() * 0.795F),
                layout.imageY() + (int) (layout.imageHeight() * 0.925F),
                0xFFFFDD55,
                false
        );

        graphics.text(
                font,
                Component.literal(tierText),
                layout.imageX() + (int) (layout.imageWidth() * 0.300F),
                layout.imageY() + (int) (layout.imageHeight() * 0.925F),
                0xFFFFFFFF,
                false
        );
    }
}