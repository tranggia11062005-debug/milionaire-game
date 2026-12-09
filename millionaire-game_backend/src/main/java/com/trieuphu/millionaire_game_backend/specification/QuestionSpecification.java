package com.trieuphu.millionaire_game_backend.specification;

import com.trieuphu.millionaire_game_backend.entity.Question;
import jakarta.persistence.criteria.Predicate;
import java.util.*;
import org.springframework.data.jpa.domain.Specification;

public final class QuestionSpecification {
  private QuestionSpecification() {}

  public static Specification<Question> filter(String search, Long difficultyId, String category) {
    return (r, q, cb) -> {
      var predicates = new ArrayList<Predicate>();
      predicates.add(cb.isTrue(r.get("active")));
      if (search != null && !search.isBlank()) {
        String term = search.strip().toLowerCase(Locale.ROOT)
            .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        predicates.add(cb.like(cb.lower(r.get("content")), "%" + term + "%", '!'));
      }
      if (difficultyId != null)
        predicates.add(cb.equal(r.get("difficulty").get("difficultyId"), difficultyId));
      if (category != null && !category.isBlank())
        predicates.add(cb.equal(cb.lower(r.get("category")), category.strip().toLowerCase(Locale.ROOT)));
      return cb.and(predicates.toArray(Predicate[]::new));
    };
  }
}
