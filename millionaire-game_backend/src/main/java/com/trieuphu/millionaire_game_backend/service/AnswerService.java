package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.request.AnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;

public interface AnswerService {
    AnswerResponse create(Long questionId, AnswerRequest request);
    AnswerResponse update(Long id, AnswerRequest request);
    void delete(Long id);
}
