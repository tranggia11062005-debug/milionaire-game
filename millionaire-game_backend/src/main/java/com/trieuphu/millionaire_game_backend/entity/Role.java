package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;

/** Persistence model; API responses are explicitly mapped to DTOs. */
@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long roleId;

    @Column(nullable = false, unique = true, length = 20)
    public String roleName;
}
