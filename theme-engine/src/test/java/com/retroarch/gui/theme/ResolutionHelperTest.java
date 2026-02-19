package com.retroarch.gui.theme;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ResolutionHelperTest {

    @Test
    public void coordinateConversion720p() {
        ResolutionHelper helper = new ResolutionHelper(1280, 720);

        assertEquals(640, helper.toPixelX(0.5));
        assertEquals(360, helper.toPixelY(0.5));
        assertEquals(1280, helper.toPixelWidth(1.0));
        assertEquals(720, helper.toPixelHeight(1.0));
        assertEquals(0, helper.toPixelX(0.0));
        assertEquals(0, helper.toPixelY(0.0));
    }

    @Test
    public void coordinateConversion1080p() {
        ResolutionHelper helper = new ResolutionHelper(1920, 1080);

        assertEquals(960, helper.toPixelX(0.5));
        assertEquals(540, helper.toPixelY(0.5));
        assertEquals(1920, helper.toPixelWidth(1.0));
        assertEquals(1080, helper.toPixelHeight(1.0));
    }

    @Test
    public void fontSizeMinimum10px() {
        ResolutionHelper helper = new ResolutionHelper(1280, 720);

        // 0.001 * 720 = 0.72 -> rounds to 1, but min is 10
        assertEquals(10, helper.toPixelFontSize(0.001));
        // 0.033 * 720 = 23.76 -> 24
        assertEquals(24, helper.toPixelFontSize(0.033));
    }

    @Test
    public void widthHeightMinimum1px() {
        ResolutionHelper helper = new ResolutionHelper(1280, 720);

        assertEquals(1, helper.toPixelWidth(0.0));
        assertEquals(1, helper.toPixelHeight(0.0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void zeroWidthThrows() {
        new ResolutionHelper(0, 720);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeHeightThrows() {
        new ResolutionHelper(1280, -1);
    }

    @Test
    public void fractionalRounding() {
        ResolutionHelper helper = new ResolutionHelper(1920, 1080);

        // 0.235 * 1920 = 451.2 -> 451
        assertEquals(451, helper.toPixelX(0.235));
        // 0.024 * 1080 = 25.92 -> 26
        assertEquals(26, helper.toPixelY(0.024));
    }
}
