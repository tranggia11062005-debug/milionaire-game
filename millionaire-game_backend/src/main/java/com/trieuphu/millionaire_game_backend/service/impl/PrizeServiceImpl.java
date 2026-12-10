package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.response.PrizeResponse;
import com.trieuphu.millionaire_game_backend.entity.Prize;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.PrizeRepository;
import com.trieuphu.millionaire_game_backend.service.PrizeService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PrizeServiceImpl implements PrizeService {
    private final PrizeRepository prizes;
    public PrizeServiceImpl(PrizeRepository prizes) {
        this.prizes = prizes;
    }

    @Override
    public List<PrizeResponse> list() {
        return prizes.findByDeletedFalseAndCurrentLevelBetweenOrderByCurrentLevel(1, 15)
                .stream().map(PrizeResponse::from).toList();
    }

    @Override
    public PrizeResponse get(int level) {
        validateLevel(level);
        return PrizeResponse.from(prizes.findByCurrentLevelAndDeletedFalse(level).orElseThrow(ApiException::missing));
    }

    @Override
    @Transactional
    public PrizeResponse create(int level, long money) {
        Prize prize = lock(level);
        if (!prize.deleted) throw ApiException.conflict("Mốc tiền thưởng đã tồn tại.");
        prize.deleted = false;
        prize.money = money;
        return PrizeResponse.from(prize);
    }

    @Override
    @Transactional
    public PrizeResponse update(int level, long money) {
        Prize prize = lockActive(level);
        prize.money = money;
        return PrizeResponse.from(prize);
    }

    @Override
    @Transactional
    public void delete(int level) {
        lockActive(level).deleted = true;
    }

    private Prize lockActive(int level) {
        Prize prize = lock(level);
        if (prize.deleted) throw ApiException.missing();
        return prize;
    }

    private Prize lock(int level) {
        validateLevel(level);
        return prizes.lockLevel(level).orElseThrow(ApiException::missing);
    }

    private static void validateLevel(int level) {
        if (level < 1 || level > 15) throw ApiException.bad("Cấp độ phải từ 1 đến 15.");
    }
}
