package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.response.ActionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.RoleResponse;
import com.trieuphu.millionaire_game_backend.service.UserService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
public class RoleController {
    private final UserService users;

    public RoleController(UserService users) {
        this.users = users;
    }

    @GetMapping
    ActionResponse<List<RoleResponse>> list() {
        return ActionResponse.ok("Đã lấy danh sách vai trò.", users.roles());
    }
}
