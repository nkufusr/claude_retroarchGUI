package com.retroarch.gui.theme;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Immutable data class holding all parsed theme tokens.
 * Coordinates are normalized 0-1; colors are Android ARGB ints.
 */
public final class ThemeTokens {

    // Carousel (system view)
    public final String carouselType;
    public final double[] carouselPos;
    public final double[] carouselSize;
    public final double carouselLogoScale;
    public final int carouselColor;
    public final int carouselMaxLogoCount;

    // Background
    public final String backgroundPath;
    public final int backgroundColor;

    // Textlist (game list)
    public final double[] textlistPos;
    public final double[] textlistSize;
    public final int textlistPrimaryColor;
    public final int textlistSelectedColor;
    public final int textlistSelectorColor;
    public final String textlistFontPath;
    public final double textlistFontSize;
    public final String textlistAlignment;
    public final double textlistLineSpacing;
    public final double textlistSelectorHeight;

    // Fonts
    public final String primaryFontPath;
    public final String secondaryFontPath;

    // Help system
    public final double[] helpPos;
    public final int helpTextColor;
    public final int helpIconColor;

    // Per-system paths
    public final Map<String, String> systemLogoPaths;
    public final Map<String, String> systemThemePaths;

    private ThemeTokens(Builder b) {
        this.carouselType = b.carouselType;
        this.carouselPos = b.carouselPos;
        this.carouselSize = b.carouselSize;
        this.carouselLogoScale = b.carouselLogoScale;
        this.carouselColor = b.carouselColor;
        this.carouselMaxLogoCount = b.carouselMaxLogoCount;
        this.backgroundPath = b.backgroundPath;
        this.backgroundColor = b.backgroundColor;
        this.textlistPos = b.textlistPos;
        this.textlistSize = b.textlistSize;
        this.textlistPrimaryColor = b.textlistPrimaryColor;
        this.textlistSelectedColor = b.textlistSelectedColor;
        this.textlistSelectorColor = b.textlistSelectorColor;
        this.textlistFontPath = b.textlistFontPath;
        this.textlistFontSize = b.textlistFontSize;
        this.textlistAlignment = b.textlistAlignment;
        this.textlistLineSpacing = b.textlistLineSpacing;
        this.textlistSelectorHeight = b.textlistSelectorHeight;
        this.primaryFontPath = b.primaryFontPath;
        this.secondaryFontPath = b.secondaryFontPath;
        this.helpPos = b.helpPos;
        this.helpTextColor = b.helpTextColor;
        this.helpIconColor = b.helpIconColor;
        this.systemLogoPaths = Collections.unmodifiableMap(
                new HashMap<String, String>(b.systemLogoPaths));
        this.systemThemePaths = Collections.unmodifiableMap(
                new HashMap<String, String>(b.systemThemePaths));
    }

    /** Returns sensible defaults for fallback rendering. */
    public static ThemeTokens defaults() {
        return new Builder().build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        String carouselType = "horizontal";
        double[] carouselPos = new double[]{0, 0};
        double[] carouselSize = new double[]{1, 1};
        double carouselLogoScale = 1.0;
        int carouselColor = 0x00000000;
        int carouselMaxLogoCount = 5;

        String backgroundPath = "";
        int backgroundColor = 0xFF111317;

        double[] textlistPos = new double[]{0.08, 0.12};
        double[] textlistSize = new double[]{0.35, 0.7};
        int textlistPrimaryColor = 0xFFFFFFFF;
        int textlistSelectedColor = 0xFFFF0000;
        int textlistSelectorColor = 0xFF1C1C1C;
        String textlistFontPath = "";
        double textlistFontSize = 0.033;
        String textlistAlignment = "left";
        double textlistLineSpacing = 1.5;
        double textlistSelectorHeight = 0.04;

        String primaryFontPath = "";
        String secondaryFontPath = "";

        double[] helpPos = new double[]{0.01, 0.98};
        int helpTextColor = 0xFFFFFFFF;
        int helpIconColor = 0xFFFFFFFF;

        Map<String, String> systemLogoPaths = new HashMap<String, String>();
        Map<String, String> systemThemePaths = new HashMap<String, String>();

        public Builder carouselType(String v) { this.carouselType = v; return this; }
        public Builder carouselPos(double[] v) { this.carouselPos = v; return this; }
        public Builder carouselSize(double[] v) { this.carouselSize = v; return this; }
        public Builder carouselLogoScale(double v) { this.carouselLogoScale = v; return this; }
        public Builder carouselColor(int v) { this.carouselColor = v; return this; }
        public Builder carouselMaxLogoCount(int v) { this.carouselMaxLogoCount = v; return this; }
        public Builder backgroundPath(String v) { this.backgroundPath = v; return this; }
        public Builder backgroundColor(int v) { this.backgroundColor = v; return this; }
        public Builder textlistPos(double[] v) { this.textlistPos = v; return this; }
        public Builder textlistSize(double[] v) { this.textlistSize = v; return this; }
        public Builder textlistPrimaryColor(int v) { this.textlistPrimaryColor = v; return this; }
        public Builder textlistSelectedColor(int v) { this.textlistSelectedColor = v; return this; }
        public Builder textlistSelectorColor(int v) { this.textlistSelectorColor = v; return this; }
        public Builder textlistFontPath(String v) { this.textlistFontPath = v; return this; }
        public Builder textlistFontSize(double v) { this.textlistFontSize = v; return this; }
        public Builder textlistAlignment(String v) { this.textlistAlignment = v; return this; }
        public Builder textlistLineSpacing(double v) { this.textlistLineSpacing = v; return this; }
        public Builder textlistSelectorHeight(double v) { this.textlistSelectorHeight = v; return this; }
        public Builder primaryFontPath(String v) { this.primaryFontPath = v; return this; }
        public Builder secondaryFontPath(String v) { this.secondaryFontPath = v; return this; }
        public Builder helpPos(double[] v) { this.helpPos = v; return this; }
        public Builder helpTextColor(int v) { this.helpTextColor = v; return this; }
        public Builder helpIconColor(int v) { this.helpIconColor = v; return this; }
        public Builder putSystemLogo(String sys, String path) {
            this.systemLogoPaths.put(sys, path); return this;
        }
        public Builder putSystemTheme(String sys, String path) {
            this.systemThemePaths.put(sys, path); return this;
        }

        public ThemeTokens build() {
            return new ThemeTokens(this);
        }
    }
}
