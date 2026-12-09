package com.trieuphu.millionaire_game_backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record PrizeRequest(
        @NotNull @PositiveOrZero @Max(9_007_199_254_740_991L) @Digits(integer = 16, fraction = 0)
        BigDecimal money) {}
