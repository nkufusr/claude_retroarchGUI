package com.retroarch.gui.theme;

/**
 * Exception thrown when theme parsing encounters a fatal error.
 */
public class ThemeParseException extends Exception {

    public ThemeParseException(String message) {
        super(message);
    }

    public ThemeParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
