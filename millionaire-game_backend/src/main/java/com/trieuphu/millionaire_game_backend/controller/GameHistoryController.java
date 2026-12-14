package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.response.*;
import com.trieuphu.millionaire_game_backend.service.GameHistoryService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class    GameHistoryController {
    private final GameHistoryService history;
    public GameHistoryController(GameHistoryService history) {
        this.history = history;
    }

    @GetMapping("/game-history")
    public DataResponse<PageResponse<SessionResponse>> list(@RequestParam(name = "page", defaultValue = "0") int page,
                                                     @RequestParam(name = "size", defaultValue = "10") int size) {
        return DataResponse.ok(history.list(page, size));
    }

    @GetMapping("/game-history/{sessionId}")
    public DataResponse<GameHistoryResponse> detail(@PathVariable("sessionId") Long id) {
        return DataResponse.ok(history.detail(id));
    }

    @GetMapping("/game-sessions/{sessionId}/answers")
    public DataResponse<List<PlayerAnswerResponse>> answers(@PathVariable("sessionId") Long id) {
        return DataResponse.ok(history.answers(id));
    }

    @GetMapping("/player-answers/{id}")
    public DataResponse<PlayerAnswerResponse> answer(@PathVariable("id") Long id) {
        return DataResponse.ok(history.answer(id));
    }
}
