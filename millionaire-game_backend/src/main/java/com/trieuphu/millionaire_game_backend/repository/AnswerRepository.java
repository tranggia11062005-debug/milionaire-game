package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.Answer;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findByQuestionQuestionIdAndActiveTrueOrderByAnswerId(Long questionId);
    List<Answer> findByQuestionQuestionIdInAndActiveTrueOrderByAnswerId(Collection<Long> questionIds);
}
