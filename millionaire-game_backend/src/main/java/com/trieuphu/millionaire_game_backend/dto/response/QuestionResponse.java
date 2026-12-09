package com.trieuphu.millionaire_game_backend.dto.response;

public record QuestionResponse(
    Long questionId,
    String content,
    Long difficultyId,
    String difficulty,
    String category,
    String explanation,
    java.util.List<AnswerResponse> answers) {}
