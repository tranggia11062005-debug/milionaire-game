package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** Persistence model; API responses are explicitly mapped to DTOs. */
@Entity
@Table(name = "game_sessions")
public class GameSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long sessionId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    public User user;

    @Column(nullable = false)
    public Instant startTime = Instant.now();

    public Instant endTime;

    @Column(nullable = false)
    public int currentLevel = 1;

    @Column(nullable = false)
    public int correctCount = 0;

    @Column(nullable = false)
    public long totalMoney = 0;

    @Column(nullable = false)
    public long safeMoney = 0;

    @Column(nullable = false, length = 20)
    public String status = "IN_PROGRESS";

    @Column(length = 30)
    public String endReason;

    @Column(nullable = false)
    public boolean answered = false;

    @Column(nullable = false)
    public Instant questionStartedAt = Instant.now();

    @Column(nullable = false)
    public int questionSeconds = 30;

    @Version public long version;
}
