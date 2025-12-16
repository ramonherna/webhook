package com.example.poswhatsapp;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "meta.whatsapp")
public record WhatsAppProperties(
    @NotBlank String verifyToken,
    @NotBlank String appSecret,
    String graphApiBaseUrl,
    String graphApiVersion,
    String accessToken,
    String phoneNumberId
) {}