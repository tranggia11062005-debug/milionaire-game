package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.request.QuestionImportRequest;
import com.trieuphu.millionaire_game_backend.dto.request.QuestionRequest;
import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.dto.response.DifficultyResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PlayerQuestionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.QuestionResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface QuestionService {
    PageResponse<QuestionResponse> list(String search, Long difficultyId, String category, int page, int size);

    QuestionResponse get(Long id);

    List<AnswerResponse> answers(Long id);

    QuestionResponse previewLevel(int level);

    PlayerQuestionResponse currentQuestion(Long sessionId, int level);

    List<DifficultyResponse> difficulties();

    QuestionResponse save(Long id, QuestionRequest request);
    int importQuestions(List<QuestionImportRequest.Row> rows);

    void delete(Long id);
}
