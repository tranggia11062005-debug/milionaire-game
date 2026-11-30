package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;

/** Persistence model; API responses are explicitly mapped to DTOs. */
@Entity
@Table(name = "difficulties")
public class Difficulty {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long difficultyId;

    @Column(nullable = false, unique = true, length = 30)
    public String levelName;
}
