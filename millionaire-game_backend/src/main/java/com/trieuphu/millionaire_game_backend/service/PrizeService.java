package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.response.PrizeResponse;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.PrizeRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PrizeService {
    private final PrizeRepository prizes;

    public PrizeService(PrizeRepository prizes) {
        this.prizes = prizes;
    }

    public List<PrizeResponse> list() {
        return prizes.findAll(Sort.by("currentLevel")).stream()
                .map(prize -> new PrizeResponse(prize.currentLevel, prize.money))
                .toList();
    }

    @Transactional
    public PrizeResponse update(int level, long money) {
        if (level < 1 || level > 15) {
            throw ApiException.bad("Mốc thưởng phải từ câu 1 đến câu 15.");
        }
        var prize = prizes.findById(level).orElseThrow(ApiException::missing);
        prize.money = money;
        return new PrizeResponse(prize.currentLevel, prize.money);
    }
}
