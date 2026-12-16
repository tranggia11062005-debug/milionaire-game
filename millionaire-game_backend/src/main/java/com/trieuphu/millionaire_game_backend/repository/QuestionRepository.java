package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.Question;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuestionRepository
    extends JpaRepository<Question, Long>, JpaSpecificationExecutor<Question> {
    @Query("""
            select q from Question q where q.active = true and q.difficulty.levelName = :difficulty
              and (select count(a) from Answer a where a.question = q and a.active = true) between 2 and 4
              and (select count(a) from Answer a
                   where a.question = q and a.active = true and a.isCorrect = true) = 1
            """)
    List<Question> findPlayableByDifficulty(@Param("difficulty") String difficulty);

    @Query("select lower(q.content) from Question q where q.active = true and lower(q.content) in :contents")
    java.util.Set<String> existingContents(@Param("contents") java.util.Collection<String> contents);
    Optional<Question> findByQuestionIdAndActiveTrue(Long id);

    Optional<Question> findFirstByActiveTrueAndDifficultyLevelNameOrderByQuestionIdAsc(String levelName);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from Question q where q.questionId = :id and q.active = true")
    Optional<Question> lockActiveById(@Param("id") Long id);
}
