package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.Answer;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findByQuestionQuestionIdAndActiveTrueOrderByAnswerId(Long questionId);
    List<Answer> findByQuestionQuestionIdInAndActiveTrueOrderByAnswerId(Collection<Long> questionIds);

    @Query("select a.question.questionId from Answer a where a.answerId = :id")
    Optional<Long> findQuestionIdForAnswer(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Answer a where a.question.questionId = :questionId and a.active = true")
    List<Answer> lockActiveForQuestion(@Param("questionId") Long questionId);
}
