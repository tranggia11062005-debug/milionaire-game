package com.trieuphu.millionaire_game_backend.dto.response;

import java.util.List;

public record UserPageResponse(
        List<UserResponse> users, int page, int size, long totalElements, int totalPages) {}
