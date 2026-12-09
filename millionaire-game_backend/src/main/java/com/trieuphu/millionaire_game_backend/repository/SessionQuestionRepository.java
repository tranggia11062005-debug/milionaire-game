package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.SessionQuestion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SessionQuestionRepository extends JpaRepository<SessionQuestion, Long> {
    @Query("""
            select sq from SessionQuestion sq join sq.session s
            where s.sessionId = :sessionId and s.user.userId = :userId
              and s.status = 'IN_PROGRESS' and s.answered = false
              and s.currentLevel = :level and sq.level = :level
            order by sq.id desc
            limit 1
            """)
    Optional<SessionQuestion> findCurrent(@Param("sessionId") Long sessionId, @Param("userId") Long userId,
                                          @Param("level") int level);
}
