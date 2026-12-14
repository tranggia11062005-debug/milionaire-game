package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.response.DataResponse;
import com.trieuphu.millionaire_game_backend.dto.response.RankingResponse;
import com.trieuphu.millionaire_game_backend.service.RankingService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rankings")
public class RankingController {
    private final RankingService rankings;

    public RankingController(RankingService rankings) {
        this.rankings = rankings;
    }

    @GetMapping
    public DataResponse<List<RankingResponse>> list(@RequestParam(name = "period", defaultValue = "all") String period) {
        return DataResponse.ok(rankings.list(period));
    }
}
