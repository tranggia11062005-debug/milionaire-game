package com.trieuphu.millionaire_game_backend.dto.response;

import java.util.List;

public record PlayerQuestionResponse(Long questionId, int level, String content, List<Choice> answers) {
    public record Choice(Long answerId, String answerText) {}
}
