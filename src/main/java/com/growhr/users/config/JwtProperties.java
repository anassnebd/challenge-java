package com.growhr.users.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMs) {

	public JwtProperties {
		if (secret == null || secret.length() < 32) {
			throw new IllegalArgumentException("app.jwt.secret doit contenir au moins 32 caractères");
		}
		if (expirationMs <= 0) {
			throw new IllegalArgumentException("app.jwt.expiration-ms doit être positif");
		}
	}
}
