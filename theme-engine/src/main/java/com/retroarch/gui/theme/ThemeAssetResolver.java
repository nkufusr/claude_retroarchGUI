package com.retroarch.gui.theme;

import java.io.File;

/**
 * Resolves theme asset paths with format fallback.
 * SVG and WebP are not natively supported on API 19, so we fall back
 * to PNG then JPG when the original file is not found.
 */
public final class ThemeAssetResolver {

    private static final String[] RASTER_EXTENSIONS = {".png", ".jpg", ".jpeg"};
    private static final String[] VECTOR_EXTENSIONS = {".svg", ".webp"};

    private final File themeRoot;

    public ThemeAssetResolver(File themeRoot) {
        this.themeRoot = themeRoot;
    }

    /**
     * Resolve an asset path relative to themeRoot, applying fallback logic.
     * <p>
     * If the file exists as-is, return its absolute path.
     * If it has a vector extension (.svg, .webp), try raster alternatives.
     * If the file does not exist at all, return the resolved absolute path anyway
     * (caller decides how to handle missing files).
     *
     * @param relativePath path from theme XML (may start with ./ or ../)
     * @return absolute path to the best available file
     */
    public String resolve(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return "";
        }

        String cleaned = relativePath;
        if (cleaned.startsWith("./")) {
            cleaned = cleaned.substring(2);
        }

        File candidate = new File(themeRoot, cleaned);
        if (candidate.isFile()) {
            return candidate.getAbsolutePath();
        }

        // Try raster fallback for vector formats
        String lower = cleaned.toLowerCase();
        for (String vecExt : VECTOR_EXTENSIONS) {
            if (lower.endsWith(vecExt)) {
                String baseName = cleaned.substring(0, cleaned.length() - vecExt.length());
                for (String rasterExt : RASTER_EXTENSIONS) {
                    File rasterFile = new File(themeRoot, baseName + rasterExt);
                    if (rasterFile.isFile()) {
                        return rasterFile.getAbsolutePath();
                    }
                }
                break;
            }
        }

        // Return the original resolved path even if missing
        return candidate.getAbsolutePath();
    }
}
