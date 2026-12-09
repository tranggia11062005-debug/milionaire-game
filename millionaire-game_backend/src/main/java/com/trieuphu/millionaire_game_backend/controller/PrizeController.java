package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.request.PrizeRequest;
import com.trieuphu.millionaire_game_backend.dto.response.PrizeResponse;
import com.trieuphu.millionaire_game_backend.service.PrizeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prizes")
public class PrizeController {
    private final PrizeService prizes;

    public PrizeController(PrizeService prizes) {
        this.prizes = prizes;
    }

    @GetMapping
    Result<List<PrizeResponse>> list() {
        return new Result<>(true, "Đã lấy bảng tiền thưởng.", prizes.list());
    }

    @PutMapping("/{level}")
    Result<PrizeResponse> update(@PathVariable("level") int level, @Valid @RequestBody PrizeRequest request) {
        return new Result<>(true, "Đã cập nhật mốc tiền thưởng.", prizes.update(level, request.money().longValueExact()));
    }

    record Result<T>(boolean success, String message, T data) {}
}
