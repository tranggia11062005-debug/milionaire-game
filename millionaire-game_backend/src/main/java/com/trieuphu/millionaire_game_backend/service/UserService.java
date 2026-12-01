package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.request.AdminUserUpdateRequest;
import com.trieuphu.millionaire_game_backend.dto.request.ProfileRequest;
import com.trieuphu.millionaire_game_backend.dto.response.UserPageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.UserResponse;

public interface UserService {
    UserPageResponse list(String search, String role, Boolean status, String sortBy, String sortDir, int page, int size);
    UserResponse get(Long id);
    UserResponse update(Long id, AdminUserUpdateRequest request);
    UserResponse updateStatus(Long id, boolean status);
    UserResponse profile();
    UserResponse updateProfile(ProfileRequest request);
}
