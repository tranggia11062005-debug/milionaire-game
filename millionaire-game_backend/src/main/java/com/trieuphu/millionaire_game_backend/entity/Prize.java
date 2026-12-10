package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;

/** Persistence model; API responses are explicitly mapped to DTOs. */
@Entity
@Table(name = "prizes")
public class Prize {
    @Id public Integer currentLevel;

    @Column(nullable = false)
    public long money;

    @Column(nullable = false, columnDefinition = "boolean default false")
    public boolean deleted;
}
