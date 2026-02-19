package com.retroarch.gui.theme;

/**
 * Converts EmulationStation normalized coordinates (0-1 range) to pixel values
 * for a given screen resolution.
 */
public final class ResolutionHelper {

    private final int screenWidth;
    private final int screenHeight;

    public ResolutionHelper(int screenWidth, int screenHeight) {
        if (screenWidth <= 0 || screenHeight <= 0) {
            throw new IllegalArgumentException(
                    "Screen dimensions must be positive: " + screenWidth + "x" + screenHeight);
        }
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
    }

    public int getScreenWidth() {
        return screenWidth;
    }

    public int getScreenHeight() {
        return screenHeight;
    }

    /** Convert normalized X coordinate to pixel X. */
    public int toPixelX(double normalized) {
        return (int) Math.round(normalized * screenWidth);
    }

    /** Convert normalized Y coordinate to pixel Y. */
    public int toPixelY(double normalized) {
        return (int) Math.round(normalized * screenHeight);
    }

    /** Convert normalized width to pixel width (minimum 1px). */
    public int toPixelWidth(double normalized) {
        return Math.max(1, (int) Math.round(normalized * screenWidth));
    }

    /** Convert normalized height to pixel height (minimum 1px). */
    public int toPixelHeight(double normalized) {
        return Math.max(1, (int) Math.round(normalized * screenHeight));
    }

    /** Convert normalized font size to pixel size (minimum 10px). */
    public int toPixelFontSize(double normalized) {
        return Math.max(10, (int) Math.round(normalized * screenHeight));
    }
}
