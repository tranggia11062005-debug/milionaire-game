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
    public Result<PageResponse<SessionResponse>> list(@RequestParam(name = "page", defaultValue = "0") int page,
                                                     @RequestParam(name = "size", defaultValue = "10") int size) {
        return new Result<>(true, history.list(page, size));
    }

    @GetMapping("/game-history/{sessionId}")
    public Result<GameHistoryResponse> detail(@PathVariable("sessionId") Long id) {
        return new Result<>(true, history.detail(id));
    }

    @GetMapping("/game-sessions/{sessionId}/answers")
    public Result<List<PlayerAnswerResponse>> answers(@PathVariable("sessionId") Long id) {
        return new Result<>(true, history.answers(id));
    }

    @GetMapping("/player-answers/{id}")
    public Result<PlayerAnswerResponse> answer(@PathVariable("id") Long id) {
        return new Result<>(true, history.answer(id));
    }

    public record Result<T>(boolean success, T data) {}
}
