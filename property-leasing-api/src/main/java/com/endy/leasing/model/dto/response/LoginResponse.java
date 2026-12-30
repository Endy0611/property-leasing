package com.endy.leasing.model.dto.response;

public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds, CurrentUserResponse user) {}
