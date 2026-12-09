package com.trieuphu.millionaire_game_backend.dto.response;

public record AnswerResult(boolean isCorrect, Long correctAnswerId, String explanation, SessionResponse session) {}
