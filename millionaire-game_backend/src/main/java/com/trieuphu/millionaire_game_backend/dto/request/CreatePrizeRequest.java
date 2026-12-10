package com.trieuphu.millionaire_game_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.*;

public record CreatePrizeRequest(@JsonAlias("level") @NotNull @Min(1) @Max(15) Integer currentLevel,
                                 @NotNull @Positive Long money) {}
