package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.PlayerAnswer;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PlayerAnswerRepository extends JpaRepository<PlayerAnswer, Long> {
    interface HistoryRow {
        Long getId();
        Long getSessionId();
        Long getOwnerId();
        Integer getLevel();
        Long getQuestionId();
        Long getAnswerId();
        String getContent();
        String getChoices();
        Boolean getCorrect();
        Instant getAnswerTime();
    }

    String HISTORY_SELECT = """
            select a.playerAnswerId as id, a.session.sessionId as sessionId, a.session.user.userId as ownerId,
                   q.level as level, a.question.questionId as questionId, a.answer.answerId as answerId,
                   q.contentSnapshot as content, q.answersSnapshot as choices, a.isCorrect as correct,
                   a.answerTime as answerTime
            from PlayerAnswer a left join SessionQuestion q on q.session = a.session and q.question = a.question
            """;

    @Query(HISTORY_SELECT + " where a.session.sessionId = :id order by a.answerTime, a.playerAnswerId")
    List<HistoryRow> history(@Param("id") Long sessionId);

    @Query(HISTORY_SELECT + " where a.playerAnswerId = :id")
    Optional<HistoryRow> answerDetail(@Param("id") Long answerId);

    @Query("""
            select a.isCorrect as correct, count(a) as answerCount
            from PlayerAnswer a join a.session s
            where (:startedFrom is null or s.startTime >= :startedFrom)
              and (:startedTo is null or s.startTime <= :startedTo)
            group by a.isCorrect
            """)
    List<AnswerCount> countByCorrectness(@Param("startedFrom") Instant from, @Param("startedTo") Instant to);

    interface AnswerCount {
        boolean getCorrect();
        long getAnswerCount();
    }
}
