package com.stridemerchant.client;

public class MerchantLayout {

    public static final int TEX_W = 1658;
    public static final int TEX_H = 949;
    public static final int ROW_HEIGHT = 34;

    private int screenWidth;
    private int screenHeight;

    private int imageX;
    private int imageY;
    private int imageWidth;
    private int imageHeight;

    public void update(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;

        float textureAspect = TEX_W / (float) TEX_H;
        float screenAspect = screenWidth / (float) screenHeight;

        if (screenAspect > textureAspect) {
            imageHeight = (int) (screenHeight * 0.90F);
            imageWidth = (int) (imageHeight * textureAspect);
        } else {
            imageWidth = (int) (screenWidth * 0.90F);
            imageHeight = (int) (imageWidth / textureAspect);
        }

        imageX = (screenWidth - imageWidth) / 2;
        imageY = (screenHeight - imageHeight) / 2;
    }

    public int imageX() {
        return imageX;
    }

    public int imageY() {
        return imageY;
    }

    public int imageWidth() {
        return imageWidth;
    }

    public int imageHeight() {
        return imageHeight;
    }

    public int screenWidth() {
        return screenWidth;
    }

    public int screenHeight() {
        return screenHeight;
    }

    public int listX() {
        return imageX + (int) (imageWidth * 0.365F);
    }

    public int listTopY() {
        return imageY + (int) (imageHeight * 0.115F);
    }

    public int listBottomY() {
        return imageY + (int) (imageHeight * 0.860F);
    }

    public int quantityColumnX() {
        return imageX + (int) (imageWidth * 0.600F);
    }

    public int costColumnX() {
        return imageX + (int) (imageWidth * 0.735F);
    }

    public int rowHighlightRightX() {
        return imageX + (int) (imageWidth * 0.900F);
    }

    public int rowHitboxWidth() {
        return rowHighlightRightX() - listX();
    }

    public int tooltipRightLimitX() {
        return imageX + (int) (imageWidth * 0.820F);
    }

    public int visibleRowCount() {
        int firstRowY = listTopY() + 24;
        int bottomLimit = listBottomY();
        return Math.max(0, (bottomLimit - firstRowY) / ROW_HEIGHT);
    }

    public int scrollbarTrackX() {
        return imageX + (int) (imageWidth * 0.875F);
    }

    public int scrollbarTrackY() {
        return listTopY() + 24;
    }

    public int scrollbarTrackWidth() {
        return Math.max(4, (int) (imageWidth * 0.008F));
    }

    public int scrollbarTrackHeight() {
        return visibleRowCount() * ROW_HEIGHT;
    }

    public boolean isOverCloseButton(double mouseX, double mouseY) {
        int x = imageX + (int) (imageWidth * 0.925F);
        int y = imageY + (int) (imageHeight * 0.025F);
        int size = (int) (imageWidth * 0.045F);

        return isInside(mouseX, mouseY, x, y, size, size);
    }

    public boolean isOverList(double mouseX, double mouseY) {
        return isInside(
                mouseX,
                mouseY,
                listX(),
                listTopY() + 24,
                rowHitboxWidth(),
                visibleRowCount() * ROW_HEIGHT
        );
    }

    private boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x &&
                mouseX <= x + width &&
                mouseY >= y &&
                mouseY <= y + height;
    }
}