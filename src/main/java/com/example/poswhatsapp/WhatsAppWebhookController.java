package com.example.poswhatsapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/webhooks/whatsapp")
public class WhatsAppWebhookController {

  private static final Logger log = LoggerFactory.getLogger(WhatsAppWebhookController.class);

  private final WhatsAppProperties props;
  private final ObjectMapper mapper;
  private final IdempotencyStore idempotencyStore;
  private final WhatsAppMessageService messageService;

  public WhatsAppWebhookController(
      WhatsAppProperties props,
      ObjectMapper mapper,
      IdempotencyStore idempotencyStore,
      WhatsAppMessageService messageService
  ) {
    this.props = props;
    this.mapper = mapper;
    this.idempotencyStore = idempotencyStore;
    this.messageService = messageService;
  }

  /**
   * Meta webhook verification handshake:
   * GET /webhooks/whatsapp?hub.mode=subscribe&hub.verify_token=...&hub.challenge=...
   */
  @GetMapping
  public ResponseEntity<String> verify(
      @RequestParam(name = "hub.mode", required = false) String mode,
      @RequestParam(name = "hub.verify_token", required = false) String token,
      @RequestParam(name = "hub.challenge", required = false) String challenge
  ) {
    if ("subscribe".equals(mode) && props.verifyToken().equals(token)) {
      return ResponseEntity.ok(challenge);
    }
    return ResponseEntity.status(403).body("forbidden");
  }

  /**
   * Incoming webhook events (messages + statuses).
   * Important: we read raw bytes to validate signature.
   */
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> receive(
      @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
      @RequestBody byte[] rawBody,
      HttpServletRequest request
  ) throws Exception {

    // 1) Verify signature (HMAC-SHA256 with Meta App Secret)
    SignatureUtils.verifyXHubSignature256(signature, rawBody, props.appSecret());

    // 2) Parse JSON
    JsonNode root = mapper.readTree(rawBody);

    // 3) Idempotency key (best-effort). We try to use message/status ids if present.
    String key = WhatsAppPayloadUtils.computeIdempotencyKey(root);
    if (key != null && !idempotencyStore.firstTime(key)) {
      log.info("Duplicate event ignored: {}", key);
      return ResponseEntity.ok().build();
    }

    // 4) Route and handle (keep it quick; do heavy work async in real deployments)
    messageService.handleWebhook(root);

    return ResponseEntity.ok().build();
  }

  @ExceptionHandler(SecurityException.class)
  public ResponseEntity<String> onSecurity(SecurityException ex) {
    // Do not leak details to caller; log for you.
    log.warn("Webhook security error: {}", ex.getMessage());
    return ResponseEntity.status(401).body("unauthorized");
  }
}