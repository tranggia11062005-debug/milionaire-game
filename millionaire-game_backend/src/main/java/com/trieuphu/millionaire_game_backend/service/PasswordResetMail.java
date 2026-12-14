package com.trieuphu.millionaire_game_backend.service;

public interface PasswordResetMail {
    void requireConfigured();

    void sendAfterCommit(String email, String token);
}
