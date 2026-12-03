package com.appjet.platform.model;

import java.time.Instant;

/** A single entry in a member's workspace activity feed. */
public record Activity(long id, String title, String detail, String icon, Instant createdAt) {
}
