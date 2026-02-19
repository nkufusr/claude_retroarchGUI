package com.retroarch.gui.theme;

import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class VariableResolverTest {

    @Test
    public void basicSubstitution() {
        Map<String, String> vars = new HashMap<String, String>();
        vars.put("color", "FF0000");
        vars.put("system.theme", "nes");
        VariableResolver resolver = new VariableResolver(vars);

        assertEquals("FF0000", resolver.resolve("${color}"));
        assertEquals("nes", resolver.resolve("${system.theme}"));
        assertEquals("prefix_nes_suffix", resolver.resolve("prefix_${system.theme}_suffix"));
    }

    @Test
    public void missingVariableReplacedWithEmpty() {
        Map<String, String> vars = new HashMap<String, String>();
        vars.put("exists", "yes");
        VariableResolver resolver = new VariableResolver(vars);

        assertEquals("", resolver.resolve("${missing}"));
        assertEquals("beforeafter", resolver.resolve("before${missing}after"));
        assertEquals("yes", resolver.resolve("${exists}"));
    }

    @Test
    public void emptyInputReturnsEmpty() {
        VariableResolver resolver = new VariableResolver(Collections.<String, String>emptyMap());

        assertEquals("", resolver.resolve(""));
        assertEquals("", resolver.resolve(null));
    }

    @Test
    public void noVariablesPassesThrough() {
        VariableResolver resolver = new VariableResolver(Collections.<String, String>emptyMap());

        assertEquals("plain text", resolver.resolve("plain text"));
        assertEquals("0.5 0.8", resolver.resolve("0.5 0.8"));
    }

    @Test
    public void multipleVariablesInOneString() {
        Map<String, String> vars = new HashMap<String, String>();
        vars.put("a", "X");
        vars.put("b", "Y");
        VariableResolver resolver = new VariableResolver(vars);

        assertEquals("X and Y", resolver.resolve("${a} and ${b}"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullVariablesMapThrows() {
        new VariableResolver(null);
    }

    @Test
    public void emptyValueVariable() {
        Map<String, String> vars = new HashMap<String, String>();
        vars.put("empty", "");
        VariableResolver resolver = new VariableResolver(vars);

        assertEquals("", resolver.resolve("${empty}"));
        assertEquals("beforeafter", resolver.resolve("before${empty}after"));
    }
}
