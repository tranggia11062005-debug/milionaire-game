package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;

/** Persistence model; API responses are explicitly mapped to DTOs. */
@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long questionId;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String content;

    @ManyToOne(optional = false)
    @JoinColumn(name = "difficulty_id")
    public Difficulty difficulty;

    @Column(nullable = false, length = 100)
    public String category;

    @Column(columnDefinition = "TEXT")
    public String explanation;

    @Column(nullable = false)
    public boolean active = true;

    @Version public long version;
}
