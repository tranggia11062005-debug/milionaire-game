package com.trieuphu.millionaire_game_backend.dto.response;

import java.util.List;

public record GameHistoryResponse(SessionResponse session, List<PlayerAnswerResponse> answers) {}
