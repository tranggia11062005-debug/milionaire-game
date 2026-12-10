package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.request.*;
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
    public Result<List<PrizeResponse>> list() {
        return new Result<>(true, prizes.list());
    }

    @GetMapping("/{level}")
    public Result<PrizeResponse> get(@PathVariable("level") int level) {
        return new Result<>(true, prizes.get(level));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<PrizeResponse> create(@Valid @RequestBody CreatePrizeRequest request) {
        return new Result<>(true, prizes.create(request.currentLevel(), request.money()));
    }

    @PutMapping("/{level}")
    public Result<PrizeResponse> update(@PathVariable("level") int level, @Valid @RequestBody UpdatePrizeRequest request) {
        return new Result<>(true, prizes.update(level, request.money()));
    }

    @DeleteMapping("/{level}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("level") int level) {
        prizes.delete(level);
    }

    public record Result<T>(boolean success, T data) {}
}
