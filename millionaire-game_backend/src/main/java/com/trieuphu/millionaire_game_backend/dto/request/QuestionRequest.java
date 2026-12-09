package com.trieuphu.millionaire_game_backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record QuestionRequest(
    @NotBlank @Size(max = 3000) String content,
    @NotNull @Positive Long difficultyId,
    @NotBlank @Size(max = 100) String category,
    @Size(max = 5000) String explanation,
    @NotNull @Size(min = 2, max = 4) List<@NotNull @Valid AnswerRequest> answers) {}
