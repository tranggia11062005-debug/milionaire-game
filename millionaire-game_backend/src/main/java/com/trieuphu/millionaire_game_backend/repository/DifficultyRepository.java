package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.Difficulty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface DifficultyRepository extends JpaRepository<Difficulty, Long> {
    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO difficulties (level_name) VALUES ('Dễ'), ('Trung bình'), ('Khó')
            ON DUPLICATE KEY UPDATE level_name = difficulties.level_name
            """, nativeQuery = true)
    void initializeDefaults();
}
