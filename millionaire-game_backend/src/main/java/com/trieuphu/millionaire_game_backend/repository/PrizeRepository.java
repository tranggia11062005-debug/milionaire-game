package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.Prize;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface PrizeRepository extends JpaRepository<Prize, Integer> {
    List<Prize> findByDeletedFalseAndCurrentLevelBetweenOrderByCurrentLevel(int first, int last);
    Optional<Prize> findByCurrentLevelAndDeletedFalse(int level);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Prize p where p.currentLevel = :level")
    Optional<Prize> lockLevel(@Param("level") int level);

    @Transactional
    @Modifying
    @Query(value = """
            insert into prizes (current_level, money, deleted) values
                (1,200000,false),(2,500000,false),(3,1000000,false),(4,2000000,false),(5,3000000,false),
                (6,6000000,false),(7,10000000,false),(8,14000000,false),(9,22000000,false),(10,30000000,false),
                (11,40000000,false),(12,60000000,false),(13,85000000,false),(14,150000000,false),(15,250000000,false)
            on duplicate key update current_level = prizes.current_level
            """, nativeQuery = true)
    void initializeDefaults();
}
