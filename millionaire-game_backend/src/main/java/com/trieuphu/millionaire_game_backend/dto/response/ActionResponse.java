package com.trieuphu.millionaire_game_backend.dto.response;

public record ActionResponse<T>(boolean success, String message, T data) {
    public static <T> ActionResponse<T> ok(String message, T data) {
        return new ActionResponse<>(true, message, data);
    }
}
