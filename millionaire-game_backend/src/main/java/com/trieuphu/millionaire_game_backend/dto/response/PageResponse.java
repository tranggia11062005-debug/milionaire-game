package com.trieuphu.millionaire_game_backend.dto.response;

public record PageResponse<T>(
    java.util.List<T> content, long totalElements, int totalPages, int number) {}
