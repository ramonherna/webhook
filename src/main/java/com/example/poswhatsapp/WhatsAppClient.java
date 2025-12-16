package com.example.poswhatsapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Thin client for WhatsApp Cloud API send message endpoint.
 * Configure META access token + phone number id.
 */
@Component
public class WhatsAppClient {

  private static final Logger log = LoggerFactory.getLogger(WhatsAppClient.class);

  private final WhatsAppProperties props;
  private final WebClient webClient;
  private final ObjectMapper mapper;

  public WhatsAppClient(WhatsAppProperties props, ObjectMapper mapper) {
    this.props = props;
    this.mapper = mapper;

    String base = props.graphApiBaseUrl() != null ? props.graphApiBaseUrl() : "https://graph.facebook.com";
    String version = props.graphApiVersion() != null ? props.graphApiVersion() : "v20.0";

    this.webClient = WebClient.builder()
        .baseUrl(base + "/" + version)
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .build();
  }

  public void sendTextMessage(String toWaId, String text) {
    // This requires:
    // - meta.whatsapp.access-token
    // - meta.whatsapp.phone-number-id
    if (props.accessToken() == null || props.accessToken().isBlank() ||
        props.phoneNumberId() == null || props.phoneNumberId().isBlank()) {
      log.warn("Skipping sendTextMessage: missing access-token or phone-number-id");
      return;
    }

    var payload = mapper.createObjectNode();
    payload.put("messaging_product", "whatsapp");
    payload.put("to", toWaId);
    payload.put("type", "text");
    var textNode = payload.putObject("text");
    textNode.put("body", text);

    webClient.post()
        .uri("/" + props.phoneNumberId() + "/messages")
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + props.accessToken())
        .bodyValue(payload)
        .retrieve()
        .bodyToMono(String.class)
        .doOnNext(res -> log.info("Sent WhatsApp message OK: {}", res))
        .doOnError(err -> log.warn("Failed to send WhatsApp message: {}", err.toString()))
        .subscribe();
  }
}