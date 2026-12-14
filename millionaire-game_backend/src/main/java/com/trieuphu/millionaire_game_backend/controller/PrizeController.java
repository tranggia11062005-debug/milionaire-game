package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.request.*;
import com.trieuphu.millionaire_game_backend.dto.response.DataResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PrizeResponse;
import com.trieuphu.millionaire_game_backend.service.PrizeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prizes")
public class PrizeController {
    private final PrizeService prizes;
    public PrizeController(PrizeService prizes) {
        this.prizes = prizes;
    }

    @GetMapping
    public DataResponse<List<PrizeResponse>> list() {
        return DataResponse.ok(prizes.list());
    }

    @GetMapping("/{level}")
    public DataResponse<PrizeResponse> get(@PathVariable("level") int level) {
        return DataResponse.ok(prizes.get(level));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DataResponse<PrizeResponse> create(@Valid @RequestBody CreatePrizeRequest request) {
        return DataResponse.ok(prizes.create(request.currentLevel(), request.money()));
    }

    @PutMapping("/{level}")
    public DataResponse<PrizeResponse> update(@PathVariable("level") int level, @Valid @RequestBody UpdatePrizeRequest request) {
        return DataResponse.ok(prizes.update(level, request.money()));
    }

    @DeleteMapping("/{level}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("level") int level) {
        prizes.delete(level);
    }
}
