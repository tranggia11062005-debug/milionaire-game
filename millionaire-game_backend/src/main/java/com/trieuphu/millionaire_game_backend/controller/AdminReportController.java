package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.response.DataResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.SessionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.StatisticsResponse;
import com.trieuphu.millionaire_game_backend.service.AdminReportService;
import java.time.Instant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminReportController {
    private final AdminReportService reports;

    public AdminReportController(AdminReportService reports) {
        this.reports = reports;
    }

    @GetMapping("/game-history")
    public DataResponse<PageResponse<SessionResponse>> history(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "from", required = false) Instant from,
            @RequestParam(name = "to", required = false) Instant to,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return DataResponse.ok(reports.history(search, status, from, to, page, size));
    }

    @GetMapping("/statistics")
    public DataResponse<StatisticsResponse> statistics(@RequestParam(name = "from", required = false) Instant from,
                                                 @RequestParam(name = "to", required = false) Instant to) {
        return DataResponse.ok(reports.statistics(from, to));
    }
}
