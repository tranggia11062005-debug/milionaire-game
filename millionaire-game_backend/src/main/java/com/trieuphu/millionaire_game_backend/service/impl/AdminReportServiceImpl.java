package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.response.PageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.SessionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.StatisticsResponse;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.mapper.ApiMapper;
import com.trieuphu.millionaire_game_backend.repository.GameSessionRepository;
import com.trieuphu.millionaire_game_backend.repository.PlayerAnswerRepository;
import com.trieuphu.millionaire_game_backend.repository.QuestionRepository;
import com.trieuphu.millionaire_game_backend.repository.UserRepository;
import com.trieuphu.millionaire_game_backend.service.AdminReportService;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminReportServiceImpl implements AdminReportService {
    private static final List<String> SESSION_STATUSES = List.of("IN_PROGRESS", "WIN", "LOSE", "STOP");

    private final GameSessionRepository sessions;
    private final PlayerAnswerRepository answers;
    private final QuestionRepository questions;
    private final UserRepository users;

    public AdminReportServiceImpl(GameSessionRepository sessions, PlayerAnswerRepository answers,
                                  QuestionRepository questions, UserRepository users) {
        this.sessions = sessions;
        this.answers = answers;
        this.questions = questions;
        this.users = users;
    }

    @Override
    public PageResponse<SessionResponse> history(String search, String status, Instant from, Instant to,
                                                 int page, int size) {
        validateRange(from, to);
        Pagination.validate(page, size);
        String searchTerm = search == null || search.isBlank() ? null : search.strip().toLowerCase(Locale.ROOT);
        String statusFilter = status == null || status.isBlank() ? null : status.strip().toUpperCase(Locale.ROOT);
        var result = sessions.adminHistory(searchTerm, statusFilter, from, to, PageRequest.of(page, size))
                .map(ApiMapper::session);
        return PageResponse.from(result);
    }

    @Override
    public StatisticsResponse statistics(Instant from, Instant to) {
        validateRange(from, to);
        Map<String, Long> statuses = new LinkedHashMap<>();
        SESSION_STATUSES.forEach(status -> statuses.put(status, 0L));
        long totalSessions = 0;
        long highestPrize = 0;
        for (var group : sessions.summarizeByStatus(from, to)) {
            statuses.replace(group.getStatus(), group.getSessionCount());
            totalSessions += group.getSessionCount();
            highestPrize = Math.max(highestPrize, group.getHighestPrize());
        }

        long totalAnswers = 0;
        long correctAnswers = 0;
        for (var group : answers.countByCorrectness(from, to)) {
            totalAnswers += group.getAnswerCount();
            if (group.getCorrect()) {
                correctAnswers = group.getAnswerCount();
            }
        }

        long activeQuestions = questions.count((root, query, criteria) -> criteria.isTrue(root.get("active")));
        long correctRate = totalAnswers == 0 ? 0 : Math.round(100.0 * correctAnswers / totalAnswers);
        return new StatisticsResponse(users.count(), activeQuestions, totalSessions, highestPrize,
                correctAnswers, totalAnswers, correctRate, statuses);
    }

    private static void validateRange(Instant from, Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw ApiException.bad("Thời điểm bắt đầu phải trước hoặc bằng thời điểm kết thúc.");
        }
    }
}
