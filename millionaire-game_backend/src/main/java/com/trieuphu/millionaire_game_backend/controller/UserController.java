package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.request.AdminUserUpdateRequest;
import com.trieuphu.millionaire_game_backend.dto.request.ProfileRequest;
import com.trieuphu.millionaire_game_backend.dto.request.UserStatusRequest;
import com.trieuphu.millionaire_game_backend.dto.response.UserPageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.UserResponse;
import com.trieuphu.millionaire_game_backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping
    Result<UserPageResponse> list(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "role", required = false) String role,
            @RequestParam(name = "status", required = false) Boolean status,
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(name = "sortDir", defaultValue = "DESC") String sortDir,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return Result.ok("Đã lấy danh sách người dùng.", users.list(search, role, status, sortBy, sortDir, page, size));
    }

    @GetMapping("/{id}")
    Result<UserResponse> get(@PathVariable("id") Long id) {
        return Result.ok("Đã lấy thông tin người dùng.", users.get(id));
    }

    @PutMapping("/{id}")
    Result<UserResponse> update(@PathVariable("id") Long id, @Valid @RequestBody AdminUserUpdateRequest request) {
        return Result.ok("Cập nhật người dùng thành công.", users.update(id, request));
    }

    @PatchMapping("/{id}/status")
    Result<UserResponse> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody UserStatusRequest request) {
        return Result.ok("Cập nhật trạng thái thành công.", users.updateStatus(id, request.status()));
    }

    @GetMapping("/profile")
    Result<UserResponse> profile() {
        return Result.ok("Đã lấy thông tin cá nhân.", users.profile());
    }

    @PutMapping("/profile")
    Result<UserResponse> updateProfile(@Valid @RequestBody ProfileRequest request) {
        return Result.ok("Cập nhật thông tin cá nhân thành công.", users.updateProfile(request));
    }

    record Result<T>(boolean success, String message, T data) {
        static <T> Result<T> ok(String message, T data) {
            return new Result<>(true, message, data);
        }
    }
}
