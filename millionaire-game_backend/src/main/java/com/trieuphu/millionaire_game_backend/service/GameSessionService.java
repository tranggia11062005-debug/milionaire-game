package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.request.SubmitAnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.response.*;
public interface GameSessionService {
    SessionResponse start();
    SessionResponse get(Long id);
    PlayerQuestionResponse current(Long id);
    AnswerResult submit(Long id, SubmitAnswerRequest request);
    PlayerQuestionResponse next(Long id);
    SessionResponse stop(Long id);
    SessionResponse result(Long id);
}
