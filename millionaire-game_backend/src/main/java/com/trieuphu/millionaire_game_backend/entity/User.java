package com.trieuphu.millionaire_game_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** Persistence model; API responses are explicitly mapped to DTOs. */
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long userId;

    @Column(nullable = false, unique = true, length = 50)
    public String username;

    @Column(nullable = false, length = 255)
    public String passwordHash;

    @Column(name = "password_plaintext")
    public Boolean passwordPlaintext;

    @Column(unique = true, length = 64)
    public String passwordResetTokenHash;

    public Instant passwordResetExpiresAt;

    @Column(nullable = false, length = 100)
    public String fullName;

    @Column(nullable = false, unique = true, length = 100)
    public String email;

    @Column(length = 20)
    public String phone;

    @ManyToOne(optional = false)
    @JoinColumn(name = "role_id")
    public Role role;

    @Column(nullable = false)
    public boolean status = true;

    @Column(nullable = false)
    public Instant createdAt = Instant.now();

    @Version public long version;

    public void clearPasswordReset() {
        passwordResetTokenHash = null;
        passwordResetExpiresAt = null;
    }
}
