package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;

/** Persistence model; API responses are explicitly mapped to DTOs. */
@Entity
@Table(name = "answers")
public class Answer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long answerId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id")
    public Question question;

    @Column(nullable = false, length = 500)
    public String answerText;

    @Column(nullable = false)
    public boolean isCorrect;

    @Column(nullable = false)
    public boolean active = true;
}
