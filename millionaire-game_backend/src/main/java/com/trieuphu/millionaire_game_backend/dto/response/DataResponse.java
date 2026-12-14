package com.trieuphu.millionaire_game_backend.dto.response;

public record DataResponse<T>(boolean success, T data) {
    public static <T> DataResponse<T> ok(T data) {
        return new DataResponse<>(true, data);
    }
}
