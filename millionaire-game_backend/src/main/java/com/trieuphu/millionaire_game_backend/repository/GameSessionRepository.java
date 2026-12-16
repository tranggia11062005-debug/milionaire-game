package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.GameSession;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
    Page<GameSession> findByUserUserIdOrderByStartTimeDescSessionIdDesc(Long userId, Pageable pageable);

    List<GameSession> findTop5ByUserUserIdOrderByStartTimeDescSessionIdDesc(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from GameSession s where s.sessionId = :id")
    Optional<GameSession> lock(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<GameSession> findFirstByUserUserIdAndStatusOrderBySessionIdDesc(Long userId, String status);

    @EntityGraph(attributePaths = "user")
    @Query("""
            select s from GameSession s join s.user u
            where (:search is null or locate(:search, lower(concat(u.username, ' ', u.fullName))) > 0)
              and (:status is null or s.status = :status)
              and (:startedFrom is null or s.startTime >= :startedFrom)
              and (:startedTo is null or s.startTime <= :startedTo)
            order by s.startTime desc, s.sessionId desc
            """)
    Page<GameSession> adminHistory(@Param("search") String search, @Param("status") String status,
                                   @Param("startedFrom") Instant from, @Param("startedTo") Instant to,
                                   Pageable pageable);

    @Query("""
            select s.status as status, count(s) as sessionCount, max(s.totalMoney) as highestPrize
            from GameSession s
            where (:startedFrom is null or s.startTime >= :startedFrom)
              and (:startedTo is null or s.startTime <= :startedTo)
            group by s.status
            """)
    List<StatusSummary> summarizeByStatus(@Param("startedFrom") Instant from, @Param("startedTo") Instant to);

    @Query("""
            select u.userId as userId, u.fullName as fullName, u.username as username,
                   s.totalMoney as money, s.correctCount as level
            from GameSession s join s.user u
            where u.status = true and s.status <> 'IN_PROGRESS' and s.endTime >= :since
              and not exists (
                  select 1 from GameSession better
                  where better.user = u and better.status <> 'IN_PROGRESS' and better.endTime >= :since
                    and (better.totalMoney > s.totalMoney
                         or (better.totalMoney = s.totalMoney and better.endTime < s.endTime)
                         or (better.totalMoney = s.totalMoney and better.endTime = s.endTime
                             and better.sessionId < s.sessionId))
              )
            order by s.totalMoney desc, s.endTime asc, s.sessionId asc
            """)
    List<RankingRow> bestFinishedSessions(@Param("since") Instant since, Pageable page);

    interface StatusSummary {
        String getStatus();
        long getSessionCount();
        long getHighestPrize();
    }

    interface RankingRow {
        Long getUserId();
        String getFullName();
        String getUsername();
        long getMoney();
        int getLevel();
    }
}
