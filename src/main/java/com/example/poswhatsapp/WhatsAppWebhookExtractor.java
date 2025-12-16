package com.example.poswhatsapp;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Extracts common fields from the Cloud API webhook.
 */
public final class WhatsAppWebhookExtractor {

  private WhatsAppWebhookExtractor() {}

  public static Extracted extract(JsonNode root) {
    String from = null;
    String text = null;
    String status = null;

    JsonNode entry = root.path("entry");
    if (entry.isArray()) {
      for (JsonNode e : entry) {
        JsonNode changes = e.path("changes");
        if (!changes.isArray()) continue;

        for (JsonNode c : changes) {
          JsonNode value = c.path("value");

          // messages
          JsonNode messages = value.path("messages");
          if (messages.isArray()) {
            for (JsonNode m : messages) {
              from = m.path("from").asText(from);
              JsonNode t = m.path("text").path("body");
              if (!t.isMissingNode()) text = t.asText(text);
            }
          }

          // statuses
          JsonNode statuses = value.path("statuses");
          if (statuses.isArray()) {
            for (JsonNode s : statuses) {
              status = s.path("status").asText(status);
            }
          }
        }
      }
    }

    return new Extracted(from, text, status);
  }

  public record Extracted(String fromWaId, String inboundText, String statusEvent) {}
}