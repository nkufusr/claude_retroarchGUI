package com.retroarch.gui.theme;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ThemeConfigTest {

    @Test
    public void forSystemSetsDefaults() {
        ThemeConfig config = ThemeConfig.forSystem("snes");
        assertEquals("snes", config.systemTheme);
        assertEquals("16-9", config.aspectRatio);
        assertEquals("", config.colorScheme);
        assertEquals("", config.fontSize);
    }

    @Test
    public void nullParametersGetDefaults() {
        ThemeConfig config = new ThemeConfig(null, null, null, null);
        assertEquals("16-9", config.aspectRatio);
        assertEquals("", config.colorScheme);
        assertEquals("", config.fontSize);
        assertEquals("arcade", config.systemTheme);
    }

    @Test
    public void explicitParametersPreserved() {
        ThemeConfig config = new ThemeConfig("4-3", "dark", "large", "genesis");
        assertEquals("4-3", config.aspectRatio);
        assertEquals("dark", config.colorScheme);
        assertEquals("large", config.fontSize);
        assertEquals("genesis", config.systemTheme);
    }
}
