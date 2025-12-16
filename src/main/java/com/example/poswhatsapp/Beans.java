package com.example.poswhatsapp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class Beans {

  @Bean
  public IdempotencyStore idempotencyStore() {
    return new IdempotencyStore(Duration.ofHours(24));
  }
}