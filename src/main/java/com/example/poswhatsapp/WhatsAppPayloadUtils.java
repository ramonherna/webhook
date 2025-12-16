package com.example.poswhatsapp;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.Iterator;

/**
 * Utilities for extracting ids from WhatsApp Cloud API webhooks.
 * The payload shape is nested: entry[].changes[].value...
 */
public final class WhatsAppPayloadUtils {

  private WhatsAppPayloadUtils() {}

  /**
   * Attempts to compute a stable idempotency key using:
   * - message id (value.messages[].id)
   * - status id (value.statuses[].id)
   * - fallback to null (caller may skip idempotency)
   */
  public static String computeIdempotencyKey(JsonNode root) {
    try {
      JsonNode entry = root.path("entry");
      if (!entry.isArray()) return null;

      for (JsonNode e : entry) {
        JsonNode changes = e.path("changes");
        if (!changes.isArray()) continue;

        for (JsonNode c : changes) {
          JsonNode value = c.path("value");

          // messages
          JsonNode messages = value.path("messages");
          if (messages.isArray()) {
            for (JsonNode m : messages) {
              String id = m.path("id").asText(null);
              if (id != null) return "wamid:" + id;
            }
          }

          // statuses
          JsonNode statuses = value.path("statuses");
          if (statuses.isArray()) {
            for (JsonNode s : statuses) {
              String id = s.path("id").asText(null);
              if (id != null) return "status:" + id;
            }
          }
        }
      }
      return null;
    } catch (Exception ignore) {
      return null;
    }
  }
}