package com.trieuphu.millionaire_game_backend.dto.response;

import com.trieuphu.millionaire_game_backend.entity.Prize;

public record PrizeResponse(int currentLevel, long money) {
    public static PrizeResponse from(Prize prize) {
        return new PrizeResponse(prize.currentLevel, prize.money);
    }
}
