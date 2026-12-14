package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.entity.User;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    private final UserRepository users;

    public CurrentUser(UserRepository users) {
        this.users = users;
    }

    public Long id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Long.valueOf(jwt.getSubject());
        }
        throw unauthorized();
    }

    public User get() {
        return users.findById(id()).filter(user -> user.status).orElseThrow(CurrentUser::unauthorized);
    }

    public void requireOwnership(Long ownerId, boolean allowAdmin) {
        if (!ownerId.equals(id()) && !(allowAdmin && "ADMIN".equals(get().role.roleName))) {
            throw ApiException.forbidden();
        }
    }

    public static ApiException unauthorized() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "Phiên đăng nhập không hợp lệ.");
    }
}
