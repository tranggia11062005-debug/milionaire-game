package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.response.PageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.SessionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.StatisticsResponse;
import java.time.Instant;

public interface AdminReportService {
    PageResponse<SessionResponse> history(String search, String status, Instant from, Instant to, int page, int size);
    StatisticsResponse statistics(Instant from, Instant to);
}
