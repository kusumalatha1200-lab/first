package com.ek;

/**
 * Json — a tiny helper shared by the servlets.
 *
 * <p>Location: {@code src/main/java/com/ek/Json.java}</p>
 *
 * <p>The project deliberately uses no JSON library, so this class escapes the few
 * characters that would otherwise break a JSON string. It keeps every servlet short
 * and easy to read.</p>
 */
public final class Json {

    private Json() {
        // Utility class: never instantiated.
    }

    /** Returns the text with quotes, backslashes and newlines escaped for JSON. */
    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder safe = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> safe.append("\\\"");
                case '\\' -> safe.append("\\\\");
                case '\n' -> safe.append("\\n");
                case '\r' -> safe.append("\\r");
                case '\t' -> safe.append("\\t");
                default -> {
                    if (c < 0x20) {
                        safe.append(String.format("\\u%04x", (int) c));
                    } else {
                        safe.append(c);
                    }
                }
            }
        }
        return safe.toString();
    }
}
