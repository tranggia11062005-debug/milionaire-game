package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "player_answers", uniqueConstraints = @UniqueConstraint(columnNames = {"session_id","question_id"}))
public class PlayerAnswer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long playerAnswerId;
    @ManyToOne(optional = false) @JoinColumn(name = "session_id")
    public GameSession session;
    @ManyToOne(optional = false) @JoinColumn(name = "question_id")
    public Question question;
    @ManyToOne(optional = false) @JoinColumn(name = "answer_id")
    public Answer answer;
    @Column(nullable = false)
    public boolean isCorrect;
    @Column(nullable = false)
    public Instant answerTime = Instant.now();
}
