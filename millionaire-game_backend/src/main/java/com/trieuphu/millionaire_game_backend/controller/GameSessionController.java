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
    public DataResponse<SessionResponse> start() { return DataResponse.ok(sessions.start()); }

    @GetMapping({"/{id}", "/{id}/status"})
    public DataResponse<SessionResponse> get(@PathVariable("id") Long id) { return DataResponse.ok(sessions.get(id)); }

    @GetMapping("/{id}/current-question")
    public DataResponse<PlayerQuestionResponse> current(@PathVariable("id") Long id) { return DataResponse.ok(sessions.current(id)); }

    @PostMapping("/{id}/submit-answer")
    public DataResponse<AnswerResult> submit(@PathVariable("id") Long id, @Valid @RequestBody SubmitAnswerRequest request) {
        return DataResponse.ok(sessions.submit(id, request));
    }

    @PostMapping("/{id}/next-question")
    public DataResponse<PlayerQuestionResponse> next(@PathVariable("id") Long id) { return DataResponse.ok(sessions.next(id)); }

    @PostMapping("/{id}/stop")
    public DataResponse<SessionResponse> stop(@PathVariable("id") Long id) { return DataResponse.ok(sessions.stop(id)); }

    @GetMapping("/{id}/result")
    public DataResponse<SessionResponse> result(@PathVariable("id") Long id) { return DataResponse.ok(sessions.result(id)); }
}
