package com.stridemerchant.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

public class MerchantTooltipRenderer {

    public static void drawTooltip(
            GuiGraphicsExtractor graphics,
            Font font,
            List<String> lines,
            int mouseX,
            int mouseY,
            int screenHeight,
            int imageX,
            int pageRight
    ) {
        int tooltipWidth = 0;

        for (String line : lines) {
            tooltipWidth = Math.max(tooltipWidth, font.width(line));
        }

        int tooltipX = mouseX + 12;
        int tooltipY = mouseY + 12;
        int tooltipHeight = lines.size() * 12 + 8;

        if (tooltipX + tooltipWidth + 12 > pageRight) {
            tooltipX = pageRight - tooltipWidth - 12;
        }

        if (tooltipX < imageX + 8) {
            tooltipX = imageX + 8;
        }

        if (tooltipY + tooltipHeight > screenHeight) {
            tooltipY = mouseY - tooltipHeight - 8;
        }

        graphics.fill(tooltipX - 4, tooltipY - 4, tooltipX + tooltipWidth + 8, tooltipY + tooltipHeight, 0xE0F3E0B8);
        graphics.fill(tooltipX - 5, tooltipY - 5, tooltipX + tooltipWidth + 9, tooltipY - 4, 0xFF3B2A1A);
        graphics.fill(tooltipX - 5, tooltipY + tooltipHeight, tooltipX + tooltipWidth + 9, tooltipY + tooltipHeight + 1, 0xFF3B2A1A);
        graphics.fill(tooltipX - 5, tooltipY - 5, tooltipX - 4, tooltipY + tooltipHeight + 1, 0xFF3B2A1A);
        graphics.fill(tooltipX + tooltipWidth + 8, tooltipY - 5, tooltipX + tooltipWidth + 9, tooltipY + tooltipHeight + 1, 0xFF3B2A1A);

        int textY = tooltipY;

        for (int i = 0; i < lines.size(); i++) {
            int color = i == 0 ? 0xFF3B2A1A : 0xFF5A3A22;
            graphics.text(font, lines.get(i), tooltipX, textY, color, false);
            textY += 12;
        }
    }
}