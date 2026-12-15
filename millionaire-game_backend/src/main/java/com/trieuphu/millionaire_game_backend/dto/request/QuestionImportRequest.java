package com.trieuphu.millionaire_game_backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record QuestionImportRequest(
        @NotNull @Size(min = 1, max = 200) List<@NotNull @Valid Row> rows) {
    public record Row(@Min(2) int line, @NotNull @Valid QuestionRequest question) {}
}
