package com.retroarch.gui.theme;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles ${variable} substitution in theme strings.
 * Single-pass resolution for Sprint 1; nested resolution added in Sprint 5.
 */
public final class VariableResolver {

    private static final Pattern VAR_PATTERN = Pattern.compile("\\$\\{([^}]+)\\}");

    private final Map<String, String> variables;

    public VariableResolver(Map<String, String> variables) {
        if (variables == null) {
            throw new IllegalArgumentException("variables must not be null");
        }
        this.variables = variables;
    }

    /**
     * Resolve all ${key} references in the input string.
     * Missing variables are replaced with empty string.
     * @param input string potentially containing ${...} references
     * @return resolved string
     */
    public String resolve(String input) {
        if (input == null || input.isEmpty()) {
            return input != null ? input : "";
        }
        if (!input.contains("${")) {
            return input;
        }
        Matcher m = VAR_PATTERN.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String key = m.group(1);
            String replacement = variables.containsKey(key) ? variables.get(key) : "";
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
