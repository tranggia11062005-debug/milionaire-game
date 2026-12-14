package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.response.RankingResponse;
import com.trieuphu.millionaire_game_backend.repository.GameSessionRepository;
import com.trieuphu.millionaire_game_backend.service.RankingService;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RankingServiceImpl implements RankingService {
    private static final int MAX_RANKINGS = 100;
    private final GameSessionRepository sessions;

    public RankingServiceImpl(GameSessionRepository sessions) {
        this.sessions = sessions;
    }

    @Override
    public List<RankingResponse> list(String period) {
        Instant since = switch (period) {
            case "week" -> Instant.now().minus(Duration.ofDays(7));
            case "month" -> Instant.now().minus(Duration.ofDays(30));
            default -> Instant.EPOCH;
        };
        var rows = sessions.bestFinishedSessions(since, PageRequest.of(0, MAX_RANKINGS));
        List<RankingResponse> result = new ArrayList<>(rows.size());
        for (var row : rows) {
            result.add(new RankingResponse(result.size() + 1, row.getUserId(), row.getFullName(),
                    row.getUsername(), row.getMoney(), row.getLevel()));
        }
        return result;
    }
}
