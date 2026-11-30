package com.trieuphu.millionaire_game_backend.dto.response;

public record LoginResponse(
        String accessToken, String tokenType, java.time.Instant expiresAt, UserResponse user) {}
