package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.response.DataResponse;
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
    public DataResponse<List<LifelineResponse>> list(@PathVariable("sessionId") Long id) {
        return DataResponse.ok(lifelines.list(id));
    }

    @PostMapping("/fifty-fifty")
    public DataResponse<LifelineResponse> fiftyFifty(@PathVariable("sessionId") Long id) {
        return DataResponse.ok(lifelines.use(id, FIFTY_FIFTY));
    }

    @PostMapping("/audience")
    public DataResponse<LifelineResponse> audience(@PathVariable("sessionId") Long id) {
        return DataResponse.ok(lifelines.use(id, AUDIENCE));
    }

    @PostMapping("/phone")
    public DataResponse<LifelineResponse> phone(@PathVariable("sessionId") Long id) {
        return DataResponse.ok(lifelines.use(id, PHONE));
    }

    @PostMapping("/expert")
    public DataResponse<LifelineResponse> expert(@PathVariable("sessionId") Long id) {
        return DataResponse.ok(lifelines.use(id, EXPERT));
    }
}
