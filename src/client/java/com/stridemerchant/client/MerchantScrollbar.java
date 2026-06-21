package com.stridemerchant.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class MerchantScrollbar {

    private boolean dragging = false;
    private int dragOffsetY = 0;

    public void draw(
            GuiGraphicsExtractor graphics,
            int scrollOffset,
            int maxScrollOffset,
            int trackX,
            int trackY,
            int trackWidth,
            int trackHeight,
            int visibleRows,
            int totalRows
    ) {
        if (!shouldShow(maxScrollOffset)) {
            return;
        }

        graphics.fill(trackX, trackY, trackX + trackWidth, trackY + trackHeight, 0x703B2A1A);
        graphics.fill(trackX + 1, trackY + 1, trackX + trackWidth - 1, trackY + trackHeight - 1, 0x40F3E0B8);

        int thumbY = getThumbY(scrollOffset, maxScrollOffset, trackY, trackHeight, visibleRows, totalRows);
        int thumbHeight = getThumbHeight(trackHeight, visibleRows, totalRows);

        graphics.fill(trackX, thumbY, trackX + trackWidth, thumbY + thumbHeight, 0xFF7A4A24);
        graphics.fill(trackX + 1, thumbY + 1, trackX + trackWidth - 1, thumbY + thumbHeight - 1, 0xFFC28A3A);
    }

    public boolean shouldShow(int maxScrollOffset) {
        return maxScrollOffset > 0;
    }

    public boolean isDragging() {
        return dragging;
    }

    public void stopDragging() {
        dragging = false;
    }

    public boolean tryStartDrag(
            double mouseX,
            double mouseY,
            int scrollOffset,
            int maxScrollOffset,
            int trackX,
            int trackY,
            int trackWidth,
            int trackHeight,
            int visibleRows,
            int totalRows
    ) {
        if (!isOverThumb(
                mouseX,
                mouseY,
                scrollOffset,
                maxScrollOffset,
                trackX,
                trackY,
                trackWidth,
                trackHeight,
                visibleRows,
                totalRows
        )) {
            return false;
        }

        dragging = true;
        dragOffsetY = (int) mouseY - getThumbY(
                scrollOffset,
                maxScrollOffset,
                trackY,
                trackHeight,
                visibleRows,
                totalRows
        );

        return true;
    }

    public int getScrollOffsetFromDrag(
            double mouseY,
            int maxScrollOffset,
            int trackY,
            int trackHeight,
            int visibleRows,
            int totalRows
    ) {
        int thumbHeight = getThumbHeight(trackHeight, visibleRows, totalRows);
        int travelHeight = trackHeight - thumbHeight;

        if (travelHeight <= 0 || maxScrollOffset <= 0) {
            return 0;
        }

        int desiredThumbY = (int) mouseY - dragOffsetY;
        int minThumbY = trackY;
        int maxThumbY = trackY + travelHeight;

        if (desiredThumbY < minThumbY) {
            desiredThumbY = minThumbY;
        }

        if (desiredThumbY > maxThumbY) {
            desiredThumbY = maxThumbY;
        }

        float scrollRatio = (desiredThumbY - trackY) / (float) travelHeight;
        return Math.round(scrollRatio * maxScrollOffset);
    }

    public boolean isOverTrack(
            double mouseX,
            double mouseY,
            int trackX,
            int trackY,
            int trackWidth,
            int trackHeight
    ) {
        return isInside(mouseX, mouseY, trackX - 4, trackY, trackWidth + 8, trackHeight);
    }

    private boolean isOverThumb(
            double mouseX,
            double mouseY,
            int scrollOffset,
            int maxScrollOffset,
            int trackX,
            int trackY,
            int trackWidth,
            int trackHeight,
            int visibleRows,
            int totalRows
    ) {
        if (!shouldShow(maxScrollOffset)) {
            return false;
        }

        int thumbY = getThumbY(scrollOffset, maxScrollOffset, trackY, trackHeight, visibleRows, totalRows);
        int thumbHeight = getThumbHeight(trackHeight, visibleRows, totalRows);

        return isInside(mouseX, mouseY, trackX - 2, thumbY, trackWidth + 4, thumbHeight);
    }

    private int getThumbHeight(int trackHeight, int visibleRows, int totalRows) {
        if (totalRows <= 0) {
            return trackHeight;
        }

        float visibleRatio = visibleRows / (float) totalRows;
        int thumbHeight = (int) (trackHeight * visibleRatio);

        return Math.max(18, Math.min(trackHeight, thumbHeight));
    }

    private int getThumbY(
            int scrollOffset,
            int maxScrollOffset,
            int trackY,
            int trackHeight,
            int visibleRows,
            int totalRows
    ) {
        int thumbHeight = getThumbHeight(trackHeight, visibleRows, totalRows);
        int travelHeight = trackHeight - thumbHeight;

        if (travelHeight <= 0 || maxScrollOffset <= 0) {
            return trackY;
        }

        return trackY + (int) ((scrollOffset / (float) maxScrollOffset) * travelHeight);
    }

    private boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x &&
                mouseX <= x + width &&
                mouseY >= y &&
                mouseY <= y + height;
    }
}