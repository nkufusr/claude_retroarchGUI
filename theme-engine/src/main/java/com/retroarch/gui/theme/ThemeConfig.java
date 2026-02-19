package com.retroarch.gui.theme;

/**
 * Value object for theme configuration parameters passed to the parser.
 */
public final class ThemeConfig {

    public final String aspectRatio;
    public final String colorScheme;
    public final String fontSize;
    public final String systemTheme;

    public ThemeConfig(String aspectRatio, String colorScheme,
                       String fontSize, String systemTheme) {
        this.aspectRatio = aspectRatio != null ? aspectRatio : "16-9";
        this.colorScheme = colorScheme != null ? colorScheme : "";
        this.fontSize = fontSize != null ? fontSize : "";
        this.systemTheme = systemTheme != null ? systemTheme : "arcade";
    }

    /** Convenience factory with only systemTheme (most common use). */
    public static ThemeConfig forSystem(String systemTheme) {
        return new ThemeConfig("16-9", "", "", systemTheme);
    }
}
