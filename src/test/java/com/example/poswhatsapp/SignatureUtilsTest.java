package com.example.poswhatsapp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SignatureUtilsTest {

  @Test
  void rejectsMissingHeader() {
    assertThrows(SecurityException.class, () ->
        SignatureUtils.verifyXHubSignature256(null, "x".getBytes(), "secret"));
  }

  @Test
  void rejectsBadHeader() {
    assertThrows(SecurityException.class, () ->
        SignatureUtils.verifyXHubSignature256("sha256=deadbeef", "x".getBytes(), "secret"));
  }
}