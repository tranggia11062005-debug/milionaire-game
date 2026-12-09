package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.Prize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface PrizeRepository extends JpaRepository<Prize, Integer> {
    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO prizes (current_level, money) VALUES
                (1, 200000), (2, 500000), (3, 1000000), (4, 2000000), (5, 3000000),
                (6, 6000000), (7, 10000000), (8, 14000000), (9, 22000000), (10, 30000000),
                (11, 40000000), (12, 60000000), (13, 85000000), (14, 150000000), (15, 250000000)
            ON DUPLICATE KEY UPDATE current_level = prizes.current_level
            """, nativeQuery = true)
    void initializeDefaults();
}
