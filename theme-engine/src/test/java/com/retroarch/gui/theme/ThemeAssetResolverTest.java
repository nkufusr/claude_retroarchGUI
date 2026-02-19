package com.retroarch.gui.theme;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ThemeAssetResolverTest {

    @Rule
    public TemporaryFolder tempDir = new TemporaryFolder();

    private ThemeAssetResolver resolver;

    @Before
    public void setUp() throws IOException {
        // Create test file structure
        File inc = tempDir.newFolder("_inc", "images");
        new File(inc, "bg.png").createNewFile();
        new File(inc, "logo.png").createNewFile();

        File fonts = tempDir.newFolder("_inc", "fonts");
        new File(fonts, "test.ttf").createNewFile();

        resolver = new ThemeAssetResolver(tempDir.getRoot());
    }

    @Test
    public void resolvesExistingFile() {
        String result = resolver.resolve("./_inc/images/bg.png");
        assertTrue(result.endsWith("_inc/images/bg.png"));
        assertTrue(new File(result).isFile());
    }

    @Test
    public void svgFallsToPng() throws IOException {
        // _inc/images/logo.png already exists, try requesting .svg version
        String result = resolver.resolve("./_inc/images/logo.svg");
        assertTrue("Should fall back to PNG: " + result,
                result.endsWith("_inc/images/logo.png"));
        assertTrue(new File(result).isFile());
    }

    @Test
    public void webpFallsToPng() throws IOException {
        String result = resolver.resolve("./_inc/images/logo.webp");
        assertTrue("Should fall back to PNG: " + result,
                result.endsWith("_inc/images/logo.png"));
    }

    @Test
    public void missingFileReturnsAbsolutePath() {
        String result = resolver.resolve("./_inc/images/nonexistent.png");
        assertTrue("Should return absolute path", result.contains("_inc/images/nonexistent.png"));
    }

    @Test
    public void emptyInputReturnsEmpty() {
        assertEquals("", resolver.resolve(""));
        assertEquals("", resolver.resolve(null));
    }

    @Test
    public void pathWithoutDotSlashPrefix() {
        String result = resolver.resolve("_inc/images/bg.png");
        assertTrue(result.endsWith("_inc/images/bg.png"));
        assertTrue(new File(result).isFile());
    }
}
