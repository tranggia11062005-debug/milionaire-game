package com.trieuphu.millionaire_game_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_]{3,50}") String username,
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 100) String email,
        @Size(max = 20) @Pattern(regexp = "^$|(?:0|\\+84)[0-9]{8,10}") String phone,
        @NotBlank @Size(min = 8, max = 72) String password,
        @JsonAlias("confirm") @NotBlank @Size(min = 8, max = 72) String confirmPassword) {}
