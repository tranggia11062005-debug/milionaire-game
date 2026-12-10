package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.response.*;
import java.util.List;

public interface GameHistoryService {
    PageResponse<SessionResponse> list(int page, int size);
    GameHistoryResponse detail(Long sessionId);
    List<PlayerAnswerResponse> answers(Long sessionId);
    PlayerAnswerResponse answer(Long answerId);
}
