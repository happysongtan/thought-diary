package com.soonja.thought_diary.global.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret,long expirationSeconds, long refreshExpirationSeconds) {
}
