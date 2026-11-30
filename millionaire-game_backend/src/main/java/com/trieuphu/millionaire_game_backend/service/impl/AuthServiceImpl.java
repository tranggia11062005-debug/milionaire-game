package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.request.ChangePasswordRequest;
import com.trieuphu.millionaire_game_backend.dto.request.RegisterRequest;
import com.trieuphu.millionaire_game_backend.dto.response.LoginResponse;
import com.trieuphu.millionaire_game_backend.dto.response.UserResponse;
import com.trieuphu.millionaire_game_backend.entity.AuthToken;
import com.trieuphu.millionaire_game_backend.entity.User;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.mapper.ApiMapper;
import com.trieuphu.millionaire_game_backend.repository.AuthTokenRepository;
import com.trieuphu.millionaire_game_backend.repository.RoleRepository;
import com.trieuphu.millionaire_game_backend.repository.UserRepository;
import com.trieuphu.millionaire_game_backend.service.AuthService;
import com.trieuphu.millionaire_game_backend.service.CurrentUser;
import jakarta.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    private static final String BCRYPT_PREFIX = "{bcrypt}";
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\W_]).{8,}$");

    private final UserRepository users;
    private final RoleRepository roles;
    private final AuthTokenRepository tokens;
    private final CurrentUser currentUser;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;

    public AuthServiceImpl(UserRepository users, RoleRepository roles, AuthTokenRepository tokens,
                           CurrentUser currentUser, PasswordEncoder passwords, JwtEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.tokens = tokens;
        this.currentUser = currentUser;
        this.passwords = passwords;
        this.encoder = encoder;
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        checkNewPassword(request.password(), request.confirmPassword());
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        if (users.existsByUsernameIgnoreCase(request.username())) {
            throw ApiException.conflict("Tên đăng nhập đã được sử dụng.");
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Email đã được sử dụng.");
        }

        User user = new User();
        user.username = request.username().toLowerCase(Locale.ROOT);
        user.fullName = request.fullName().strip();
        user.email = email;
        user.phone = request.phone() == null || request.phone().isBlank() ? null : request.phone().strip();
        user.passwordHash = request.password();
        user.passwordPlaintext = true;
        user.role = roles.findByRoleNameIgnoreCase("PLAYER").orElseThrow(() ->
                new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa cấu hình vai trò người chơi."));
        try {
            return ApiMapper.user(users.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw ApiException.conflict("Tên đăng nhập hoặc email đã được sử dụng.");
        }
    }

    @Override
    public LoginResponse login(String login, String password) {
        String identifier = login.strip();
        User user = users.lockByUsername(identifier)
                .or(() -> users.lockByEmail(identifier))
                .orElse(null);
        if (user == null || !user.status || !matches(password, user)) {
            throw invalidLogin();
        }

        Instant now = Instant.now();
        Instant expiry = now.plus(Duration.ofHours(8));
        String id = UUID.randomUUID().toString();
        var claims = JwtClaimsSet.builder()
                .issuer(TOKEN_ISSUER).subject(user.userId.toString())
                .issuedAt(now).expiresAt(expiry).id(id).build();
        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

        AuthToken stored = new AuthToken();
        stored.tokenId = id;
        stored.user = user;
        stored.expiresAt = expiry;
        tokens.save(stored);
        return new LoginResponse(token, "Bearer", expiry, ApiMapper.user(user));
    }

    @Override
    public void logout(String tokenId) {
        tokens.deleteSession(tokenId, currentUser.id());
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        checkNewPassword(request.newPassword(), request.confirmPassword());
        Long userId = currentUser.id();
        User user = users.lockById(userId).filter(account -> account.status)
                .orElseThrow(CurrentUser::unauthorized);
        if (!matches(request.currentPassword(), user)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Mật khẩu hiện tại không đúng.");
        }
        if (request.newPassword().equals(request.currentPassword())) {
            throw ApiException.bad("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        user.passwordHash = request.newPassword();
        user.passwordPlaintext = true;
        tokens.deleteUserSessions(userId);
    }

    @Override
    public UserResponse me() {
        return ApiMapper.user(currentUser.get());
    }

    private boolean matches(String password, User user) {
        String stored = user.passwordHash;
        if (stored == null) {
            return false;
        }
        // Rows created before the format flag may contain either a BCrypt hash or plain text.
        if (!Boolean.TRUE.equals(user.passwordPlaintext) && isBcrypt(stored)) {
            String hash = stored.startsWith(BCRYPT_PREFIX) ? stored.substring(BCRYPT_PREFIX.length()) : stored;
            return matchesEncoded(password, hash);
        }
        return MessageDigest.isEqual(stored.getBytes(StandardCharsets.UTF_8),
                password.getBytes(StandardCharsets.UTF_8));
    }

    private boolean matchesEncoded(String password, String hash) {
        return passwordBytes(password) <= 72 && passwords.matches(password, hash);
    }

    private static boolean isBcrypt(String stored) {
        return stored.startsWith(BCRYPT_PREFIX) || stored.matches("\\$2[aby]?\\$\\d{2}\\$[./A-Za-z0-9]{53}");
    }

    private static void checkNewPassword(String password, String confirm) {
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw ApiException.bad("Mật khẩu phải có ít nhất 8 ký tự, gồm chữ thường, chữ hoa, chữ số và ký tự đặc biệt.");
        }
        if (!password.equals(confirm)) {
            throw ApiException.bad("Mật khẩu xác nhận chưa khớp.");
        }
    }

    private static int passwordBytes(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length;
    }

    private static ApiException invalidLogin() {
        return new ApiException(HttpStatus.UNAUTHORIZED,
                "Thông tin đăng nhập không hợp lệ hoặc tài khoản đã bị khóa.");
    }
}
