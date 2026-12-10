package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.entity.LifelineType;
import com.trieuphu.millionaire_game_backend.dto.response.LifelineResponse;
import java.util.List;

public interface LifelineService {
    List<LifelineResponse> list(Long sessionId);
    LifelineResponse use(Long sessionId, LifelineType type);
}
