package com.retroarch.gui.theme;

import org.junit.Test;

import static org.junit.Assert.*;

public class ThemeTokensTest {

    @Test
    public void defaultsHaveSensibleValues() {
        ThemeTokens defaults = ThemeTokens.defaults();

        assertEquals("horizontal", defaults.carouselType);
        assertNotNull(defaults.carouselPos);
        assertEquals(2, defaults.carouselPos.length);
        assertNotNull(defaults.systemLogoPaths);
        assertNotNull(defaults.systemThemePaths);
        assertTrue(defaults.systemLogoPaths.isEmpty());
    }

    @Test
    public void builderProducesCorrectTokens() {
        ThemeTokens tokens = ThemeTokens.builder()
                .carouselType("vertical")
                .carouselColor(0xFFFF0000)
                .carouselMaxLogoCount(7)
                .textlistFontSize(0.05)
                .putSystemLogo("nes", "/path/to/nes.png")
                .build();

        assertEquals("vertical", tokens.carouselType);
        assertEquals(0xFFFF0000, tokens.carouselColor);
        assertEquals(7, tokens.carouselMaxLogoCount);
        assertEquals(0.05, tokens.textlistFontSize, 0.001);
        assertEquals("/path/to/nes.png", tokens.systemLogoPaths.get("nes"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void systemLogoPathsAreImmutable() {
        ThemeTokens tokens = ThemeTokens.defaults();
        tokens.systemLogoPaths.put("test", "value");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void systemThemePathsAreImmutable() {
        ThemeTokens tokens = ThemeTokens.defaults();
        tokens.systemThemePaths.put("test", "value");
    }
}
