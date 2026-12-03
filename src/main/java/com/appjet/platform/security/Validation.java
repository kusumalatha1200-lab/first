package com.appjet.platform.security;

import java.util.regex.Pattern;

/**
 * Shared server-side field validation. Each method returns {@code null} when the value is
 * acceptable, otherwise a short user-facing message that the UI can show inline.
 */
public final class Validation {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");
    private static final Pattern HAS_LETTER = Pattern.compile(".*[A-Za-z].*");
    private static final Pattern HAS_DIGIT = Pattern.compile(".*\\d.*");

    private Validation() {
    }

    public static String name(String value) {
        if (value == null || value.isBlank()) {
            return "Please enter your name.";
        }
        if (value.trim().length() < 2) {
            return "Please use at least 2 characters.";
        }
        if (value.trim().length() > 80) {
            return "Please use 80 characters or fewer.";
        }
        return null;
    }

    public static String email(String value) {
        if (value == null || value.isBlank()) {
            return "Please enter your email address.";
        }
        if (value.trim().length() > 160 || !EMAIL.matcher(value.trim()).matches()) {
            return "Please enter a valid email address.";
        }
        return null;
    }

    public static String password(String value) {
        if (value == null || value.isEmpty()) {
            return "Please enter a password.";
        }
        if (value.length() < 8) {
            return "Use at least 8 characters.";
        }
        if (value.length() > 128) {
            return "Use 128 characters or fewer.";
        }
        if (!HAS_LETTER.matcher(value).matches() || !HAS_DIGIT.matcher(value).matches()) {
            return "Include at least one letter and one number.";
        }
        return null;
    }

    public static String topic(String value) {
        if (value == null || value.isBlank()) {
            return "Please choose a topic.";
        }
        return value.trim().length() > 60 ? "Please choose a topic from the list." : null;
    }

    public static String message(String value) {
        if (value == null || value.isBlank()) {
            return "Please tell us how we can help.";
        }
        if (value.trim().length() < 10) {
            return "Please add a little more detail (10 characters or more).";
        }
        if (value.trim().length() > 2000) {
            return "Please keep your message under 2000 characters.";
        }
        return null;
    }
}
