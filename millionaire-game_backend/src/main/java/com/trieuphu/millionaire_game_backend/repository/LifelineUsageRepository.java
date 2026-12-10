package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.*;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LifelineUsageRepository extends JpaRepository<LifelineUsage, Long> {
    List<LifelineUsage> findBySessionSessionId(Long sessionId);
    boolean existsBySessionSessionIdAndType(Long sessionId, LifelineType type);
}
