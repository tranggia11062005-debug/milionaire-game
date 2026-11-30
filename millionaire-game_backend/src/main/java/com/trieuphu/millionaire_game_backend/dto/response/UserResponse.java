package com.trieuphu.millionaire_game_backend.dto.response;

public record UserResponse(
        Long userId,
        String username,
        String fullName,
        String email,
        String phone,
        String role,
        boolean status,
        java.time.Instant createdAt) {}
