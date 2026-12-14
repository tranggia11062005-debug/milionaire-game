package com.trieuphu.millionaire_game_backend.dto.response;

import java.util.Map;

public record StatisticsResponse(
        long totalUsers,
        long totalQuestions,
        long totalSessions,
        long highestPrize,
        long correctAnswers,
        long totalAnswers,
        long correctRate,
        Map<String, Long> statuses) {}
