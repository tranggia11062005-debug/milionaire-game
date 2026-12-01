package com.trieuphu.millionaire_game_backend.dto.request;

import jakarta.validation.constraints.NotNull;

public record UserStatusRequest(@NotNull Boolean status) {}
