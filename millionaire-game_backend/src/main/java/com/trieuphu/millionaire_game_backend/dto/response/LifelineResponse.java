package com.trieuphu.millionaire_game_backend.dto.response;

import com.trieuphu.millionaire_game_backend.entity.LifelineType;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record LifelineResponse(LifelineType type, boolean used, Instant usedAt, Integer level, Effect result) {
    public record Effect(List<Long> eliminatedAnswerIds, Map<Long,Integer> votes,
                         Long suggestedAnswerId, String hint) {}
}
