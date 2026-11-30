package com.trieuphu.millionaire_game_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8, max = 72) String newPassword,
        @JsonAlias("confirm") @NotBlank @Size(min = 8, max = 72) String confirmPassword) {}
