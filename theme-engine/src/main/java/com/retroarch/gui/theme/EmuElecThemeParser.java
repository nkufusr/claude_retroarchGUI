package com.retroarch.gui.theme;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Parses EmuELEC classic theme.xml format (formatVersion 4-7).
 * <p>
 * Extracts variables, system view (carousel, background, help), and basic view
 * (textlist) tokens. Handles include directives, color normalization, and
 * coordinate parsing.
 * <p>
 * Pure Java -- no Android framework dependencies.
 */
public final class EmuElecThemeParser implements ThemeParser {

    @Override
    public String getName() {
        return "EmuELEC Classic";
    }

    @Override
    public boolean canParse(File themeRoot) {
        if (themeRoot == null || !themeRoot.isDirectory()) return false;
        File themeXml = new File(themeRoot, "theme.xml");
        return themeXml.isFile();
    }

    @Override
    public ThemeTokens parse(File themeRoot, ThemeConfig config) throws ThemeParseException {
        if (themeRoot == null || !themeRoot.isDirectory()) {
            throw new ThemeParseException("Theme root is null or not a directory");
        }

        File themeXml = new File(themeRoot, "theme.xml");
        if (!themeXml.isFile()) {
            throw new ThemeParseException("theme.xml not found in " + themeRoot);
        }

        Map<String, String> vars = new HashMap<String, String>();
        vars.put("system.theme", config.systemTheme);

        Map<String, String> raw = new HashMap<String, String>();

        try {
            parseFile(themeXml, themeRoot, vars, raw, 0);
        } catch (ThemeParseException e) {
            throw e;
        } catch (Exception e) {
            throw new ThemeParseException("Failed to parse theme: " + e.getMessage(), e);
        }

        VariableResolver resolver = new VariableResolver(vars);
        ThemeAssetResolver assets = new ThemeAssetResolver(themeRoot);

        return buildTokens(resolver, assets, raw, themeRoot, config);
    }

    /**
     * Recursively parse a theme XML file, processing includes.
     * @param depth recursion guard (max 10 levels)
     */
    private void parseFile(File xmlFile, File themeRoot,
                           Map<String, String> vars, Map<String, String> raw,
                           int depth) throws Exception {
        if (depth > 10) return; // prevent infinite include loops

        Document doc = loadDocument(xmlFile);
        if (doc == null) return;

        // Parse variables section
        parseVariables(doc, vars);

        // Parse include directives
        NodeList includes = doc.getElementsByTagName("include");
        for (int i = 0; i < includes.getLength(); i++) {
            Node node = includes.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) continue;
            String includePath = node.getTextContent();
            if (includePath == null || includePath.trim().isEmpty()) continue;

            VariableResolver resolver = new VariableResolver(vars);
            String resolvedPath = resolver.resolve(includePath.trim());

            File includeFile = resolveRelativeFile(xmlFile.getParentFile(), resolvedPath);
            if (includeFile.isFile()) {
                parseFile(includeFile, themeRoot, vars, raw, depth + 1);
            }
        }

        // Parse view elements (system, basic, detailed, video)
        parseViewElements(doc, "system", raw);
        parseViewElements(doc, "basic", raw);
        parseViewElements(doc, "detailed", raw);

        // Also parse inside <feature supported="carousel"> blocks
        NodeList features = doc.getElementsByTagName("feature");
        for (int i = 0; i < features.getLength(); i++) {
            Element feature = (Element) features.item(i);
            parseViewElementsInParent(feature, "system", raw);
        }
    }

    private Document loadDocument(File xmlFile) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // Disable DTD to prevent XXE
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputStream in = new FileInputStream(xmlFile);
            try {
                return builder.parse(in);
            } finally {
                in.close();
            }
        } catch (Exception e) {
            return null;
        }
    }

    private void parseVariables(Document doc, Map<String, String> vars) {
        NodeList list = doc.getElementsByTagName("variables");
        for (int i = 0; i < list.getLength(); i++) {
            Element el = (Element) list.item(i);
            NodeList children = el.getChildNodes();
            for (int j = 0; j < children.getLength(); j++) {
                Node n = children.item(j);
                if (n.getNodeType() != Node.ELEMENT_NODE) continue;
                Element child = (Element) n;
                String name = child.getTagName();
                String value = child.getTextContent();
                if (value != null) {
                    vars.put(name, value.trim());
                }
            }
        }
    }

    private void parseViewElements(Document doc, String viewName, Map<String, String> raw) {
        NodeList views = doc.getElementsByTagName("view");
        for (int i = 0; i < views.getLength(); i++) {
            Element view = (Element) views.item(i);
            String nameAttr = view.getAttribute("name");
            if (nameAttr == null) continue;
            if (matchesViewName(nameAttr, viewName)) {
                parseComponentElements(view, raw);
            }
        }
    }

    private void parseViewElementsInParent(Element parent, String viewName,
                                            Map<String, String> raw) {
        NodeList views = parent.getElementsByTagName("view");
        for (int i = 0; i < views.getLength(); i++) {
            Element view = (Element) views.item(i);
            String nameAttr = view.getAttribute("name");
            if (nameAttr == null) continue;
            if (matchesViewName(nameAttr, viewName)) {
                parseComponentElements(view, raw);
            }
        }
    }

    private boolean matchesViewName(String nameAttr, String target) {
        for (String n : nameAttr.split("[\\s,]+")) {
            if (n.trim().equalsIgnoreCase(target)) return true;
        }
        return false;
    }

    private void parseComponentElements(Element viewElement, Map<String, String> raw) {
        NodeList children = viewElement.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node n = children.item(i);
            if (n.getNodeType() != Node.ELEMENT_NODE) continue;
            Element el = (Element) n;
            String componentType = el.getTagName();
            String componentName = el.getAttribute("name");
            if (componentName == null || componentName.isEmpty()) continue;

            NodeList props = el.getChildNodes();
            for (int j = 0; j < props.getLength(); j++) {
                Node p = props.item(j);
                if (p.getNodeType() != Node.ELEMENT_NODE) continue;
                Element prop = (Element) p;
                String key = componentType + "." + componentName + "." + prop.getTagName();
                String value = prop.getTextContent();
                if (value != null) {
                    raw.put(key, value.trim());
                }
            }
        }
    }

    private File resolveRelativeFile(File baseDir, String path) {
        String cleaned = path;
        if (cleaned.startsWith("./")) {
            cleaned = cleaned.substring(2);
        }
        return new File(baseDir, cleaned);
    }

    // -- Token building --

    private ThemeTokens buildTokens(VariableResolver resolver, ThemeAssetResolver assets,
                                     Map<String, String> raw, File themeRoot,
                                     ThemeConfig config) {
        ThemeTokens.Builder b = ThemeTokens.builder();

        // Carousel tokens
        b.carouselType(resolveRaw(resolver, raw, "carousel.systemcarousel.type", "horizontal"));
        b.carouselPos(parsePair(resolveRaw(resolver, raw, "carousel.systemcarousel.pos", "0 0")));
        b.carouselSize(parsePair(resolveRaw(resolver, raw, "carousel.systemcarousel.size", "1 1")));
        b.carouselLogoScale(parseDouble(
                resolveRaw(resolver, raw, "carousel.systemcarousel.logoScale", "1.0"), 1.0));
        b.carouselColor(normalizeColor(
                resolveRaw(resolver, raw, "carousel.systemcarousel.color", "00000000")));
        b.carouselMaxLogoCount((int) parseDouble(
                resolveRaw(resolver, raw, "carousel.systemcarousel.maxLogoCount", "5"), 5));

        // Background
        String bgPath = resolveRaw(resolver, raw, "image.background.path", "");
        b.backgroundPath(bgPath.isEmpty() ? "" : assets.resolve(bgPath));
        String bgColorVar = resolver.resolve("${backgroundColor}");
        String bgColorDefault = (bgColorVar == null || bgColorVar.isEmpty()) ? "111317" : bgColorVar;
        b.backgroundColor(normalizeColor(
                resolveRaw(resolver, raw, "image.background.backgroundColor", bgColorDefault)));

        // Textlist tokens (basic view)
        b.textlistPos(parsePair(resolveRaw(resolver, raw, "textlist.gamelist.pos", "0.08 0.12")));
        b.textlistSize(parsePair(resolveRaw(resolver, raw, "textlist.gamelist.size", "0.35 0.7")));
        b.textlistPrimaryColor(normalizeColor(
                resolveRaw(resolver, raw, "textlist.gamelist.primaryColor", "ffffff")));
        b.textlistSelectedColor(normalizeColor(
                resolveRaw(resolver, raw, "textlist.gamelist.selectedColor", "ff0000")));
        b.textlistSelectorColor(normalizeColor(
                resolveRaw(resolver, raw, "textlist.gamelist.selectorColor", "1c1c1c")));

        String textlistFont = resolveRaw(resolver, raw, "textlist.gamelist.fontPath", "");
        b.textlistFontPath(textlistFont.isEmpty() ? "" : assets.resolve(textlistFont));
        b.textlistFontSize(parseDouble(
                resolveRaw(resolver, raw, "textlist.gamelist.fontSize", "0.033"), 0.033));
        b.textlistAlignment(resolveRaw(resolver, raw, "textlist.gamelist.alignment", "left"));
        b.textlistLineSpacing(parseDouble(
                resolveRaw(resolver, raw, "textlist.gamelist.lineSpacing", "1.5"), 1.5));
        b.textlistSelectorHeight(parseDouble(
                resolveRaw(resolver, raw, "textlist.gamelist.selectorHeight", "0.04"), 0.04));

        // Help system
        b.helpPos(parsePair(resolveRaw(resolver, raw, "helpsystem.help.pos", "0.01 0.98")));
        b.helpTextColor(normalizeColor(
                resolveRaw(resolver, raw, "helpsystem.help.textColor", "ffffff")));
        b.helpIconColor(normalizeColor(
                resolveRaw(resolver, raw, "helpsystem.help.iconColor", "ffffff")));

        // Fonts (from help system or variables)
        String helpFont = resolveRaw(resolver, raw, "helpsystem.help.fontPath", "");
        String primaryFont = helpFont.isEmpty() ? "" : assets.resolve(helpFont);
        b.primaryFontPath(primaryFont);
        b.secondaryFontPath(primaryFont); // same font for now

        // Per-system logo paths: scan subdirectories
        File[] systemDirs = themeRoot.listFiles();
        if (systemDirs != null) {
            for (File dir : systemDirs) {
                if (!dir.isDirectory()) continue;
                String dirName = dir.getName();
                if (dirName.startsWith("_") || dirName.startsWith(".")) continue;

                File sysThemeXml = new File(dir, "theme.xml");
                if (sysThemeXml.isFile()) {
                    b.putSystemTheme(dirName, sysThemeXml.getAbsolutePath());

                    // Look for logo image
                    File logoInc = new File(dir, "_inc/system.png");
                    if (logoInc.isFile()) {
                        b.putSystemLogo(dirName, logoInc.getAbsolutePath());
                    }
                }
            }
        }

        return b.build();
    }

    private String resolveRaw(VariableResolver resolver, Map<String, String> raw,
                               String key, String defaultValue) {
        String value = raw.get(key);
        if (value == null || value.isEmpty()) return defaultValue;
        return resolver.resolve(value);
    }

    // -- Parsing utilities --

    static double[] parsePair(String value) {
        if (value == null || value.isEmpty()) return new double[]{0, 0};
        String[] parts = value.trim().split("\\s+");
        if (parts.length < 2) return new double[]{0, 0};
        try {
            return new double[]{Double.parseDouble(parts[0]), Double.parseDouble(parts[1])};
        } catch (NumberFormatException e) {
            return new double[]{0, 0};
        }
    }

    static double parseDouble(String value, double fallback) {
        if (value == null || value.isEmpty()) return fallback;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /**
     * Normalize color string to Android ARGB int.
     * Accepts: RRGGBB, RRGGBBAA, #RRGGBB, #RRGGBBAA.
     * EmuELEC convention: AA is appended (not prepended like Android).
     */
    static int normalizeColor(String value) {
        if (value == null || value.isEmpty()) return 0xFFFFFFFF;
        String s = value.trim().replace("#", "");

        // Handle empty or non-hex gracefully
        if (s.isEmpty()) return 0xFFFFFFFF;

        try {
            if (s.length() == 6) {
                // RRGGBB -> 0xFFRRGGBB (fully opaque)
                long rgb = Long.parseLong(s, 16);
                return (int) (0xFF000000L | rgb);
            } else if (s.length() == 8) {
                // RRGGBBAA -> 0xAARRGGBB (EmuELEC puts alpha last)
                long rrggbb = Long.parseLong(s.substring(0, 6), 16);
                long aa = Long.parseLong(s.substring(6, 8), 16);
                return (int) ((aa << 24) | rrggbb);
            }
        } catch (NumberFormatException e) {
            // fall through
        }
        return 0xFFFFFFFF;
    }
}
