package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.entity.User;

public interface CurrentUser {
    Long id();
    User get();
    void requireOwnership(Long ownerId, boolean allowAdmin);
}
