package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.request.AdminUserUpdateRequest;
import com.trieuphu.millionaire_game_backend.dto.request.ProfileRequest;
import com.trieuphu.millionaire_game_backend.dto.response.UserPageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.UserResponse;
import com.trieuphu.millionaire_game_backend.entity.User;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.mapper.ApiMapper;
import com.trieuphu.millionaire_game_backend.repository.AuthTokenRepository;
import com.trieuphu.millionaire_game_backend.repository.UserRepository;
import com.trieuphu.millionaire_game_backend.service.CurrentUser;
import com.trieuphu.millionaire_game_backend.service.UserService;
import java.util.Locale;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private static final Set<String> SORT_FIELDS = Set.of("username", "fullName", "email", "createdAt");
    private final UserRepository users;
    private final AuthTokenRepository tokens;
    private final CurrentUser currentUser;

    public UserServiceImpl(UserRepository users, AuthTokenRepository tokens, CurrentUser currentUser) {
        this.users = users;
        this.tokens = tokens;
        this.currentUser = currentUser;
    }

    @Override
    public UserPageResponse list(String search, String role, Boolean status, String sortBy, String sortDir, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw ApiException.bad("Trang phải từ 0 và kích thước trang từ 1 đến 100.");
        }
        if (search != null && search.length() > 100 || role != null && role.length() > 20) {
            throw ApiException.bad("Thông tin tìm kiếm hoặc lọc quá dài.");
        }
        if (!SORT_FIELDS.contains(sortBy)) {
            throw ApiException.bad("Trường sắp xếp không hợp lệ.");
        }
        var direction = Sort.Direction.fromOptionalString(sortDir)
                .orElseThrow(() -> ApiException.bad("Thứ tự sắp xếp phải là ASC hoặc DESC."));
        var pageable = PageRequest.of(page, size, Sort.by(direction, sortBy).and(Sort.by("userId")));
        var result = users.searchUsers(normalizeFilter(search), normalizeFilter(role), status, pageable)
                .map(ApiMapper::user);
        return new UserPageResponse(result.getContent(), page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Override
    public UserResponse get(Long id) {
        return ApiMapper.user(users.findById(id).orElseThrow(ApiException::missing));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, AdminUserUpdateRequest request) {
        User user = users.lockById(id).orElseThrow(ApiException::missing);
        applyProfile(user, request.profile());
        applyStatus(user, request.status());
        return flushProfile(user);
    }

    @Override
    @Transactional
    public UserResponse updateStatus(Long id, boolean status) {
        User user = users.lockById(id).orElseThrow(ApiException::missing);
        applyStatus(user, status);
        return ApiMapper.user(user);
    }

    @Override
    public UserResponse profile() {
        return ApiMapper.user(currentUser.get());
    }

    @Override
    @Transactional
    public UserResponse updateProfile(ProfileRequest request) {
        User user = users.lockById(currentUser.id()).filter(account -> account.status)
                .orElseThrow(CurrentUser::unauthorized);
        applyProfile(user, request);
        return flushProfile(user);
    }

    private void applyProfile(User user, ProfileRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCaseAndUserIdNot(email, user.userId)) {
            throw ApiException.conflict("Email đã được sử dụng.");
        }
        if (!user.email.equalsIgnoreCase(email)) {
            user.clearPasswordReset();
        }
        user.email = email;
        user.fullName = request.fullName().strip();
        user.phone = request.phone() == null || request.phone().isEmpty() ? null : request.phone();
    }

    private void applyStatus(User user, boolean status) {
        if (user.status == status) {
            return;
        }
        if ("ADMIN".equalsIgnoreCase(user.role.roleName)) {
            throw ApiException.forbidden();
        }
        user.status = status;
        if (!status) {
            user.clearPasswordReset();
            tokens.deleteUserSessions(user.userId);
        }
    }

    private UserResponse flushProfile(User user) {
        try {
            users.flush();
            return ApiMapper.user(user);
        } catch (DataIntegrityViolationException exception) {
            throw ApiException.conflict("Email đã được sử dụng.");
        }
    }

    private static String normalizeFilter(String value) {
        return value == null || value.isBlank() ? null : value.strip().toLowerCase(Locale.ROOT);
    }
}
