package com.trieuphu.millionaire_game_backend.dto.request;

import jakarta.validation.constraints.*;

public record AnswerRequest(@NotBlank @Size(max = 500) String answerText, @NotNull Boolean isCorrect) {}
