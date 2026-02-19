package com.retroarch.gui.theme;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class EmuElecThemeParserTest {

    private EmuElecThemeParser parser;

    @Rule
    public TemporaryFolder tempDir = new TemporaryFolder();

    @Before
    public void setUp() {
        parser = new EmuElecThemeParser();
    }

    @Test
    public void canParseDetectsThemeXml() throws IOException {
        File root = tempDir.newFolder("theme");
        assertFalse(parser.canParse(root));

        new File(root, "theme.xml").createNewFile();
        assertTrue(parser.canParse(root));
    }

    @Test
    public void canParseReturnsFalseForNull() {
        assertFalse(parser.canParse(null));
    }

    @Test
    public void parseThemeFixture() throws Exception {
        URL fixtureUrl = getClass().getClassLoader().getResource("theme-fixture/theme.xml");
        assertNotNull("theme-fixture/theme.xml must exist on classpath", fixtureUrl);

        File themeRoot = new File(fixtureUrl.toURI()).getParentFile();
        ThemeConfig config = ThemeConfig.forSystem("nes");

        ThemeTokens tokens = parser.parse(themeRoot, config);
        assertNotNull(tokens);

        // Carousel parsed from fixture
        assertEquals("horizontal", tokens.carouselType);
        assertArrayEquals(new double[]{0.0, 0.0}, tokens.carouselPos, 0.001);
        assertArrayEquals(new double[]{1.0, 1.0}, tokens.carouselSize, 0.001);
        assertEquals(1.03, tokens.carouselLogoScale, 0.001);
        assertEquals(5, tokens.carouselMaxLogoCount);

        // Carousel color: ${systemCarouselColor} -> FF8C00 -> 0xFFFF8C00
        assertEquals(0xFFFF8C00, tokens.carouselColor);

        // Textlist from basic view
        assertArrayEquals(new double[]{0.23, 0.03}, tokens.textlistPos, 0.001);
        assertArrayEquals(new double[]{0.535, 0.9}, tokens.textlistSize, 0.001);
        assertEquals(0xFFFFFFFF, tokens.textlistPrimaryColor);
        assertEquals(0xFFFF0000, tokens.textlistSelectedColor);
        assertEquals(0.033, tokens.textlistFontSize, 0.001);

        // Textlist extended fields
        assertEquals("center", tokens.textlistAlignment);
        assertEquals(1.8, tokens.textlistLineSpacing, 0.001);
        assertEquals(0.05, tokens.textlistSelectorHeight, 0.001);

        // Help system
        assertArrayEquals(new double[]{0.010, 0.98}, tokens.helpPos, 0.001);
        assertEquals(0xFFFFFFFF, tokens.helpTextColor);
        assertEquals(0xFFAABBCC, tokens.helpIconColor);
    }

    @Test
    public void parseWithIncludeDirective() throws Exception {
        File root = tempDir.newFolder("include-theme");
        File incDir = new File(root, "_inc");
        incDir.mkdirs();

        // Main theme.xml with include
        writeFile(new File(root, "theme.xml"),
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<theme>\n" +
                "  <formatVersion>4</formatVersion>\n" +
                "  <include>./_inc/base.xml</include>\n" +
                "  <view name=\"system\">\n" +
                "    <helpsystem name=\"help\">\n" +
                "      <textColor>aabbcc</textColor>\n" +
                "    </helpsystem>\n" +
                "  </view>\n" +
                "</theme>");

        // Included file with variables and carousel
        writeFile(new File(incDir, "base.xml"),
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<theme>\n" +
                "  <variables>\n" +
                "    <mainColor>00FF00</mainColor>\n" +
                "  </variables>\n" +
                "  <view name=\"basic\">\n" +
                "    <textlist name=\"gamelist\">\n" +
                "      <primaryColor>${mainColor}</primaryColor>\n" +
                "      <pos>0.1 0.2</pos>\n" +
                "      <size>0.5 0.6</size>\n" +
                "      <fontSize>0.04</fontSize>\n" +
                "    </textlist>\n" +
                "  </view>\n" +
                "</theme>");

        ThemeTokens tokens = parser.parse(root, ThemeConfig.forSystem("nes"));

        // Variable from included file should be resolved
        assertEquals(0xFF00FF00, tokens.textlistPrimaryColor);
        assertArrayEquals(new double[]{0.1, 0.2}, tokens.textlistPos, 0.001);
        assertEquals(0.04, tokens.textlistFontSize, 0.001);
        // Help text color from main file
        assertEquals(0xFFAABBCC, tokens.helpTextColor);
    }

    @Test(expected = ThemeParseException.class)
    public void parseNullRootThrows() throws Exception {
        parser.parse(null, ThemeConfig.forSystem("nes"));
    }

    @Test(expected = ThemeParseException.class)
    public void parseMissingThemeXmlThrows() throws Exception {
        File root = tempDir.newFolder("empty");
        parser.parse(root, ThemeConfig.forSystem("nes"));
    }

    @Test
    public void getName() {
        assertEquals("EmuELEC Classic", parser.getName());
    }

    // -- Color normalization tests --

    @Test
    public void colorNormalization6Digit() {
        // RRGGBB -> 0xFFRRGGBB
        assertEquals(0xFFFF8C00, EmuElecThemeParser.normalizeColor("FF8C00"));
        assertEquals(0xFF000000, EmuElecThemeParser.normalizeColor("000000"));
        assertEquals(0xFFFFFFFF, EmuElecThemeParser.normalizeColor("ffffff"));
    }

    @Test
    public void colorNormalization8Digit() {
        // RRGGBBAA -> 0xAARRGGBB
        assertEquals(0x001C1C1C, EmuElecThemeParser.normalizeColor("1c1c1c00"));
        assertEquals(0xFFFF0000, EmuElecThemeParser.normalizeColor("ff0000ff"));
        assertEquals(0x80808080, EmuElecThemeParser.normalizeColor("80808080"));
    }

    @Test
    public void colorNormalizationWithHash() {
        assertEquals(0xFFFF0000, EmuElecThemeParser.normalizeColor("#FF0000"));
        assertEquals(0x00FFFFFF, EmuElecThemeParser.normalizeColor("#FFFFFF00"));
    }

    @Test
    public void colorNormalizationInvalid() {
        assertEquals(0xFFFFFFFF, EmuElecThemeParser.normalizeColor(null));
        assertEquals(0xFFFFFFFF, EmuElecThemeParser.normalizeColor(""));
        assertEquals(0xFFFFFFFF, EmuElecThemeParser.normalizeColor("xyz"));
    }

    @Test
    public void parsePairValid() {
        assertArrayEquals(new double[]{0.5, 0.8}, EmuElecThemeParser.parsePair("0.5 0.8"), 0.001);
        assertArrayEquals(new double[]{0.0, 1.0}, EmuElecThemeParser.parsePair("0 1"), 0.001);
    }

    @Test
    public void parsePairInvalid() {
        assertArrayEquals(new double[]{0, 0}, EmuElecThemeParser.parsePair(null), 0.001);
        assertArrayEquals(new double[]{0, 0}, EmuElecThemeParser.parsePair(""), 0.001);
        assertArrayEquals(new double[]{0, 0}, EmuElecThemeParser.parsePair("abc"), 0.001);
    }

    @Test
    public void parseCommaSeparatedViewNames() throws Exception {
        File root = tempDir.newFolder("comma-theme");
        writeFile(new File(root, "theme.xml"),
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<theme>\n" +
                "  <formatVersion>4</formatVersion>\n" +
                "  <view name=\"basic,detailed\">\n" +
                "    <textlist name=\"gamelist\">\n" +
                "      <pos>0.1 0.2</pos>\n" +
                "      <size>0.3 0.4</size>\n" +
                "      <primaryColor>00ff00</primaryColor>\n" +
                "      <alignment>right</alignment>\n" +
                "      <lineSpacing>2.0</lineSpacing>\n" +
                "      <selectorHeight>0.06</selectorHeight>\n" +
                "    </textlist>\n" +
                "  </view>\n" +
                "</theme>");

        ThemeTokens tokens = parser.parse(root, ThemeConfig.forSystem("nes"));

        // basic,detailed view should match "basic" target
        assertArrayEquals(new double[]{0.1, 0.2}, tokens.textlistPos, 0.001);
        assertArrayEquals(new double[]{0.3, 0.4}, tokens.textlistSize, 0.001);
        assertEquals(0xFF00FF00, tokens.textlistPrimaryColor);
        assertEquals("right", tokens.textlistAlignment);
        assertEquals(2.0, tokens.textlistLineSpacing, 0.001);
        assertEquals(0.06, tokens.textlistSelectorHeight, 0.001);
    }

    @Test
    public void defaultTextlistAlignmentAndLineSpacing() throws Exception {
        File root = tempDir.newFolder("defaults-theme");
        writeFile(new File(root, "theme.xml"),
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<theme>\n" +
                "  <formatVersion>4</formatVersion>\n" +
                "</theme>");

        ThemeTokens tokens = parser.parse(root, ThemeConfig.forSystem("nes"));
        assertEquals("left", tokens.textlistAlignment);
        assertEquals(1.5, tokens.textlistLineSpacing, 0.001);
        assertEquals(0.04, tokens.textlistSelectorHeight, 0.001);
    }

    private void writeFile(File file, String content) throws IOException {
        FileWriter writer = new FileWriter(file);
        try {
            writer.write(content);
        } finally {
            writer.close();
        }
    }
}
