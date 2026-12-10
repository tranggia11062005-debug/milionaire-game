package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.response.PrizeResponse;
import java.util.List;

public interface PrizeService {
    List<PrizeResponse> list();
    PrizeResponse get(int level);
    PrizeResponse create(int level, long money);
    PrizeResponse update(int level, long money);
    void delete(int level);
}
