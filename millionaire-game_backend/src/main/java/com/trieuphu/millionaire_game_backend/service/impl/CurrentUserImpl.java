package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.entity.User;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.UserRepository;
import com.trieuphu.millionaire_game_backend.service.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserImpl implements CurrentUser {
    private final UserRepository users;

    public CurrentUserImpl(UserRepository users) {
        this.users = users;
    }

    @Override
    public Long id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Long.valueOf(jwt.getSubject());
        }
        throw ApiException.invalidSession();
    }

    @Override
    public User get() {
        return users.findById(id()).filter(user -> user.status).orElseThrow(ApiException::invalidSession);
    }

    @Override
    public void requireOwnership(Long ownerId, boolean allowAdmin) {
        if (!ownerId.equals(id()) && !(allowAdmin && "ADMIN".equals(get().role.roleName))) {
            throw ApiException.forbidden();
        }
    }
}
