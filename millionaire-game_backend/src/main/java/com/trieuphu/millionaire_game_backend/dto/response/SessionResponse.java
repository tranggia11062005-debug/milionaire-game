package com.trieuphu.millionaire_game_backend.dto.response;

public record SessionResponse(
        Long sessionId,
        Long userId,
        String fullName,
        String username,
        java.time.Instant startTime,
        java.time.Instant endTime,
        int currentLevel,
        int correctCount,
        long totalMoney,
        long safeMoney,
        String status,
        String endReason,
        boolean answered,
        java.time.Instant questionStartedAt,
        int questionSeconds) {}
