package com.trieuphu.millionaire_game_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
public record SubmitAnswerRequest(@NotNull @Positive Long questionId, @NotNull @Positive Long answerId) {}
