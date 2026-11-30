package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** Persistence model; API responses are explicitly mapped to DTOs. */
@Entity
@Table(name = "auth_tokens")
public class AuthToken {
    @Id
    @Column(length = 64)
    public String tokenId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    public User user;

    @Column(nullable = false)
    public Instant expiresAt;
}
