package com.retroarch.gui.theme;

import java.io.File;

/**
 * Interface for theme parsers. Implementations handle specific theme formats
 * (EmuELEC classic, ES-DE extended, etc.).
 */
public interface ThemeParser {

    /**
     * Parse a theme directory into ThemeTokens.
     * @param themeRoot root directory of the theme (contains theme.xml)
     * @param config theme configuration (aspect ratio, color scheme, system)
     * @return parsed theme tokens
     * @throws ThemeParseException if parsing fails fatally
     */
    ThemeTokens parse(File themeRoot, ThemeConfig config) throws ThemeParseException;

    /**
     * Check if this parser can handle the given theme directory.
     * @param themeRoot root directory to probe
     * @return true if this parser recognizes the format
     */
    boolean canParse(File themeRoot);

    /** Human-readable parser name for logging. */
    String getName();
}
