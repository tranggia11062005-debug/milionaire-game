package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.request.ChangePasswordRequest;
import com.trieuphu.millionaire_game_backend.dto.request.ForgotPasswordRequest;
import com.trieuphu.millionaire_game_backend.dto.request.LoginRequest;
import com.trieuphu.millionaire_game_backend.dto.request.RegisterRequest;
import com.trieuphu.millionaire_game_backend.dto.request.ResetPasswordRequest;
import com.trieuphu.millionaire_game_backend.dto.response.ActionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.LoginResponse;
import com.trieuphu.millionaire_game_backend.dto.response.UserResponse;
import com.trieuphu.millionaire_game_backend.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger AUDIT = LoggerFactory.getLogger("auth.audit");
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    ActionResponse<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ActionResponse.ok("Đăng ký thành công.", auth.register(request));
    }

    @PostMapping("/login")
    LoginResponse login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = auth.login(request.login(), request.password());
        AUDIT.info("Login succeeded for userId={}", response.user().userId());
        return response;
    }

    @PostMapping("/logout")
    ActionResponse<Void> logout(@AuthenticationPrincipal Jwt jwt) {
        auth.logout(jwt.getId());
        return ActionResponse.ok("Đăng xuất thành công.", null);
    }

    @PutMapping("/change-password")
    ActionResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        auth.changePassword(request);
        return ActionResponse.ok("Đổi mật khẩu thành công.", null);
    }

    @PostMapping("/forgot-password")
    ActionResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        auth.forgotPassword(request);
        return ActionResponse.ok("Nếu email thuộc một tài khoản đang hoạt động, bạn sẽ nhận được hướng dẫn đặt lại mật khẩu.", null);
    }

    @PostMapping("/reset-password")
    ActionResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        auth.resetPassword(request);
        return ActionResponse.ok("Đặt lại mật khẩu thành công.", null);
    }

    @GetMapping("/me")
    UserResponse me() {
        return auth.me();
    }
}
