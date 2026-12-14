package com.finora.identity.web;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds, String refreshToken) {}