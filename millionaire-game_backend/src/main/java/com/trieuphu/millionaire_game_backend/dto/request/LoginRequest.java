package com.trieuphu.millionaire_game_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@JsonAlias({"username", "email"}) @NotBlank String login, @NotBlank String password) {}
