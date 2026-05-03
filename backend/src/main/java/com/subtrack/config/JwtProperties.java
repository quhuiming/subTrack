package com.subtrack.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "subtrack.jwt")
public record JwtProperties(String secret, long expirationMinutes) {
}
