package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.response.LifelineResponse;
import com.trieuphu.millionaire_game_backend.service.LifelineService;
import static com.trieuphu.millionaire_game_backend.entity.LifelineType.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/game-sessions/{sessionId}/lifelines")
public class LifelineController {
    private final LifelineService lifelines;

    public LifelineController(LifelineService lifelines) {
        this.lifelines = lifelines;
    }

    @GetMapping
    public Result<List<LifelineResponse>> list(@PathVariable("sessionId") Long id) {
        return new Result<>(true, lifelines.list(id));
    }

    @PostMapping("/fifty-fifty")
    public Result<LifelineResponse> fiftyFifty(@PathVariable("sessionId") Long id) {
        return new Result<>(true, lifelines.use(id, FIFTY_FIFTY));
    }

    @PostMapping("/audience")
    public Result<LifelineResponse> audience(@PathVariable("sessionId") Long id) {
        return new Result<>(true, lifelines.use(id, AUDIENCE));
    }

    @PostMapping("/phone")
    public Result<LifelineResponse> phone(@PathVariable("sessionId") Long id) {
        return new Result<>(true, lifelines.use(id, PHONE));
    }

    @PostMapping("/expert")
    public Result<LifelineResponse> expert(@PathVariable("sessionId") Long id) {
        return new Result<>(true, lifelines.use(id, EXPERT));
    }

    public record Result<T>(boolean success, T data) {}
}
