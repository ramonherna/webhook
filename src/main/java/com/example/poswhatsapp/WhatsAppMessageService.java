package com.example.poswhatsapp;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Replace this with your POS logic:
 * - create/update orders
 * - respond via WhatsApp client
 * - store messages/statuses
 */
@Service
public class WhatsAppMessageService {

  private static final Logger log = LoggerFactory.getLogger(WhatsAppMessageService.class);

  private final WhatsAppClient client;
  private final SimplePosOrderService pos;

  public WhatsAppMessageService(WhatsAppClient client, SimplePosOrderService pos) {
    this.client = client;
    this.pos = pos;
  }

  public void handleWebhook(JsonNode root) {
    // Very small "router"
    var extracted = WhatsAppWebhookExtractor.extract(root);

    if (extracted.inboundText() != null) {
      log.info("Inbound message from {}: {}", extracted.fromWaId(), extracted.inboundText());

      // POS: update conversation/order state
      var reply = pos.handleInbound(extracted.fromWaId(), extracted.inboundText());

      // Reply back
      if (reply != null && !reply.isBlank()) {
        client.sendTextMessage(extracted.fromWaId(), reply);
      }
    }

    if (extracted.statusEvent() != null) {
      log.info("Status update: {}", extracted.statusEvent());
      // TODO: persist status to DB, etc.
    }
  }
}