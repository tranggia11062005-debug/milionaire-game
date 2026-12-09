package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.request.SubmitAnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.response.*;
import com.trieuphu.millionaire_game_backend.service.GameSessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/game-sessions")
public class GameSessionController {
    private final GameSessionService sessions;
    public GameSessionController(GameSessionService sessions) { this.sessions = sessions; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<SessionResponse> start() { return new Result<>(true, sessions.start()); }

    @GetMapping({"/{id}", "/{id}/status"})
    public Result<SessionResponse> get(@PathVariable("id") Long id) { return new Result<>(true, sessions.get(id)); }

    @GetMapping("/{id}/current-question")
    public Result<PlayerQuestionResponse> current(@PathVariable("id") Long id) { return new Result<>(true, sessions.current(id)); }

    @PostMapping("/{id}/submit-answer")
    public Result<AnswerResult> submit(@PathVariable("id") Long id, @Valid @RequestBody SubmitAnswerRequest request) {
        return new Result<>(true, sessions.submit(id, request));
    }

    @PostMapping("/{id}/next-question")
    public Result<PlayerQuestionResponse> next(@PathVariable("id") Long id) { return new Result<>(true, sessions.next(id)); }

    @PostMapping("/{id}/stop")
    public Result<SessionResponse> stop(@PathVariable("id") Long id) { return new Result<>(true, sessions.stop(id)); }

    @GetMapping("/{id}/result")
    public Result<SessionResponse> result(@PathVariable("id") Long id) { return new Result<>(true, sessions.result(id)); }

    public record Result<T>(boolean success, T data) {}
}
