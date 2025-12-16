package com.example.poswhatsapp;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class SignatureUtils {

  private SignatureUtils() {}

  /**
   * Verifies X-Hub-Signature-256 header: "sha256=<hex>" using HMAC-SHA256(appSecret, rawBody).
   */
  public static void verifyXHubSignature256(String headerValue, byte[] rawBody, String appSecret) {
    if (appSecret == null || appSecret.isBlank()) {
      throw new SecurityException("Missing meta.whatsapp.app-secret");
    }
    if (headerValue == null || !headerValue.startsWith("sha256=")) {
      throw new SecurityException("Missing/invalid X-Hub-Signature-256");
    }

    String expected = "sha256=" + hmacSha256Hex(appSecret, rawBody);
    if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
        headerValue.getBytes(StandardCharsets.UTF_8))) {
      throw new SecurityException("Invalid X-Hub-Signature-256");
    }
  }

  private static String hmacSha256Hex(String secret, byte[] body) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      byte[] out = mac.doFinal(body);

      StringBuilder sb = new StringBuilder(out.length * 2);
      for (byte b : out) sb.append(String.format("%02x", b));
      return sb.toString();
    } catch (Exception e) {
      throw new RuntimeException("HMAC calculation failed", e);
    }
  }
}