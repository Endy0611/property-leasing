package com.endy.leasing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** secret comes from the JWT_SECRET environment variable (no default in prod). */
@ConfigurationProperties("app.jwt")
public record JwtProperties(String secret, long expiresMinutes) {

    public JwtProperties {
        if (secret == null || secret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret (JWT_SECRET) must be at least 32 bytes long");
        }
        if (expiresMinutes <= 0) {
            throw new IllegalStateException("app.jwt.expires-minutes must be positive");
        }
    }
}
