package com.trieuphu.millionaire_game_backend.dto.response;

public record RankingResponse(int rank, Long userId, String fullName, String username, long money, int level) {}
