package com.example.poswhatsapp;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;

/**
 * Simple in-memory idempotency store for webhook events.
 * Replace with Redis/DB in production.
 */
public class IdempotencyStore {

  private final Cache<String, Boolean> cache;

  public IdempotencyStore(Duration ttl) {
    this.cache = Caffeine.newBuilder()
        .expireAfterWrite(ttl)
        .maximumSize(100_000)
        .build();
  }

  public boolean firstTime(String key) {
    Boolean existing = cache.asMap().putIfAbsent(key, Boolean.TRUE);
    return existing == null;
  }
}