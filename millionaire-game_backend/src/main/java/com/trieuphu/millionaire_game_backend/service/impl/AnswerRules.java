package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.exception.ApiException;

final class AnswerRules {
    private AnswerRules() {}

    static boolean hasValidCount(int count) {
        return count >= 2 && count <= 4;
    }

    static boolean hasSingleCorrect(long count) {
        return count == 1;
    }

    static void requireSingleCorrect(long count) {
        if (!hasSingleCorrect(count)) {
            throw ApiException.bad("Câu hỏi phải có đúng một đáp án chính xác.");
        }
    }
}
