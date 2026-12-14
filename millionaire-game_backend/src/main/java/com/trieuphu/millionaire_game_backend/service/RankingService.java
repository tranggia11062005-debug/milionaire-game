package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.response.RankingResponse;
import java.util.List;

public interface RankingService {
    List<RankingResponse> list(String period);
}
