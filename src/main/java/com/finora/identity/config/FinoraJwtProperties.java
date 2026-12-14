package com.finora.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "finora.jwt")
public record FinoraJwtProperties(String secret, String issuer, String audience) {}