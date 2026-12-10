package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "lifeline_usage", uniqueConstraints = @UniqueConstraint(columnNames = {"session_id", "lifeline_type"}))
public class LifelineUsage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long lifelineId;
    @ManyToOne(optional = false) @JoinColumn(name = "session_id")
    public GameSession session;
    @Enumerated(EnumType.STRING) @Column(name = "lifeline_type", nullable = false)
    public LifelineType type;
    @Column(nullable = false)
    public Instant usedAt;
    public int level;
    @Column(columnDefinition = "TEXT", nullable = false)
    public String resultJson;
}
