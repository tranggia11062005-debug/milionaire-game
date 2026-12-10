package com.trieuphu.millionaire_game_backend.dto.response;

import java.time.Instant;

public record PlayerAnswerResponse(Long playerAnswerId, Long sessionId, Integer level, Long questionId,
                                   String content, Long chosenAnswerId, String chosenAnswerText,
                                   AnswerResponse correctAnswer, boolean isCorrect, Instant answerTime) {}
