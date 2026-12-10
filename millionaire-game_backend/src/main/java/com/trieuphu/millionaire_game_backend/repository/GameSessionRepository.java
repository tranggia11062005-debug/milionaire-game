package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.GameSession;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
    Page<GameSession> findByUserUserIdOrderByStartTimeDescSessionIdDesc(Long userId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from GameSession s where s.sessionId = :id")
    Optional<GameSession> lock(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<GameSession> findFirstByUserUserIdAndStatusOrderBySessionIdDesc(Long userId, String status);
}
