package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.exception.ApiException;

final class Pagination {
    private Pagination() {}

    static void validate(int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw ApiException.bad("Trang phải từ 0 và kích thước trang từ 1 đến 100.");
        }
    }
}
