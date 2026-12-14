package com.trieuphu.millionaire_game_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserRoleRequest(@NotBlank @Pattern(regexp = "ADMIN|PLAYER") String role) {}
