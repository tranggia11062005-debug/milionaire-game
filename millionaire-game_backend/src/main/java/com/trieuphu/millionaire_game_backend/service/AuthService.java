package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.request.ChangePasswordRequest;
import com.trieuphu.millionaire_game_backend.dto.request.ForgotPasswordRequest;
import com.trieuphu.millionaire_game_backend.dto.request.RegisterRequest;
import com.trieuphu.millionaire_game_backend.dto.request.ResetPasswordRequest;
import com.trieuphu.millionaire_game_backend.dto.response.LoginResponse;
import com.trieuphu.millionaire_game_backend.dto.response.UserResponse;

public interface AuthService {
    String TOKEN_ISSUER = "millionaire-game";

    UserResponse register(RegisterRequest request);

    LoginResponse login(String login, String password);

    void logout(String tokenId);

    void changePassword(ChangePasswordRequest request);
    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);

    UserResponse me();
}
