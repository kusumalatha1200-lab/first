package com.appjet.platform.model;

import java.time.Instant;

/** A registered platform member. Password material is always stored as a salted hash. */
public record User(long id, String name, String email, String passwordHash, Instant createdAt) {

    public String firstName() {
        String trimmed = name == null ? "" : name.trim();
        int space = trimmed.indexOf(' ');
        return space > 0 ? trimmed.substring(0, space) : trimmed;
    }

    public String initials() {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            return "N";
        }
        String[] parts = trimmed.split("\\s+");
        StringBuilder initials = new StringBuilder();
        initials.append(Character.toUpperCase(parts[0].charAt(0)));
        if (parts.length > 1) {
            initials.append(Character.toUpperCase(parts[parts.length - 1].charAt(0)));
        }
        return initials.toString();
    }
}
