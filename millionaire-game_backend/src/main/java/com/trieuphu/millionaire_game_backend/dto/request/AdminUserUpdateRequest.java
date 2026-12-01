package com.trieuphu.millionaire_game_backend.dto.request;

import jakarta.validation.constraints.*;

public record AdminUserUpdateRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 100) String email,
        @Pattern(regexp = "^(?:0[0-9]{9}|\\+84[0-9]{9}|)$") String phone,
        @NotNull Boolean status) {
    public ProfileRequest profile() {
        return new ProfileRequest(fullName, email, phone);
    }
}
