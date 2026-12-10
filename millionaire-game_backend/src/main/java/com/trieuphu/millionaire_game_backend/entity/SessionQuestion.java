package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;

/** Persistence model; API responses are explicitly mapped to DTOs. */
@Entity
@Table(name = "session_questions")
public class SessionQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "session_id")
    public GameSession session;

    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id")
    public Question question;

    @Column(nullable = false)
    public int level;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String contentSnapshot;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String answersSnapshot;

    @Column(columnDefinition = "TEXT")
    public String remainingAnswersSnapshot;

    public String playableAnswers() {
        return remainingAnswersSnapshot == null ? answersSnapshot : remainingAnswersSnapshot;
    }

    @Column(columnDefinition = "TEXT")
    public String explanationSnapshot;

    @Column(nullable = false)
    public long prizeMoney;
}
