package com.trieuphu.millionaire_game_backend.dto.request;

import jakarta.validation.constraints.*;

public record UpdatePrizeRequest(@NotNull @Positive Long money) {}
