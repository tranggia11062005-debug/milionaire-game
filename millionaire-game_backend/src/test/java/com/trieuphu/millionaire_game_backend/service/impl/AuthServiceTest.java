package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.entity.AuthToken;
import com.trieuphu.millionaire_game_backend.entity.Role;
import com.trieuphu.millionaire_game_backend.entity.User;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.AuthTokenRepository;
import com.trieuphu.millionaire_game_backend.repository.RoleRepository;
import com.trieuphu.millionaire_game_backend.repository.UserRepository;
import com.trieuphu.millionaire_game_backend.service.CurrentUser;
import com.trieuphu.millionaire_game_backend.service.PasswordResetMail;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    private static final String PASSWORD = "DemoOnly#162";
    @Mock UserRepository users;
    @Mock RoleRepository roles;
    @Mock AuthTokenRepository tokens;
    @Mock CurrentUser actor;
    @Mock JwtEncoder encoder;
    @Mock PasswordResetMail resetMail;

    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder(4);
    private final User player = new User();
    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AuthServiceImpl(users, roles, tokens, actor, passwords, encoder, resetMail);
        player.userId = 7L;
        player.username = "player";
        player.status = true;
        player.passwordHash = passwords.encode(PASSWORD);
        player.passwordPlaintext = false;
        player.role = new Role();
        player.role.roleName = "PLAYER";
        when(users.lockByUsername("player")).thenReturn(Optional.of(player));
    }

    @Test
    void validLoginReturnsTokenAndStoresMatchingSession() {
        when(encoder.encode(any())).thenReturn(Jwt.withTokenValue("encoded-test-token")
                .header("alg", "HS256").subject("7").build());

        var response = service.login(" player ", PASSWORD);

        assertThat(response.accessToken()).isEqualTo("encoded-test-token");
        var encoded = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        var stored = ArgumentCaptor.forClass(AuthToken.class);
        verify(encoder).encode(encoded.capture());
        verify(tokens).save(stored.capture());
        assertThat(stored.getValue().user).isSameAs(player);
        assertThat(stored.getValue().tokenId).isEqualTo(encoded.getValue().getClaims().getId());
        assertThat(stored.getValue().expiresAt).isEqualTo(encoded.getValue().getClaims().getExpiresAt());
    }

    @Test
    void wrongPasswordDoesNotIssueToken() {
        assertThatThrownBy(() -> service.login("player", "WrongPassword9!"))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.status).isEqualTo(HttpStatus.UNAUTHORIZED));
        verifyNoInteractions(tokens, encoder);
    }

    @Test
    void lockedAccountCannotLogInWithCorrectPassword() {
        player.status = false;
        assertThatThrownBy(() -> service.login("player", PASSWORD))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.status).isEqualTo(HttpStatus.UNAUTHORIZED));
        verifyNoInteractions(tokens, encoder);
    }
}
