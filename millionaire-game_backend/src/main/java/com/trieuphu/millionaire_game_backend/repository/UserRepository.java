package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.User;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameIgnoreCase(String username);
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndUserIdNot(String email, Long userId);

    @Query("select u.userId from User u where upper(u.email) = upper(:email)")
    Optional<Long> findUserIdByEmailIgnoreCase(@Param("email") String email);

    @Query("select u.userId from User u where u.passwordResetTokenHash = :tokenHash")
    Optional<Long> findUserIdByPasswordResetTokenHash(@Param("tokenHash") String tokenHash);

    @Query("""
            select u from User u
            where (:search is null or locate(:search, lower(u.username)) > 0
                or locate(:search, lower(u.fullName)) > 0 or locate(:search, lower(u.email)) > 0)
              and (:role is null or lower(u.role.roleName) = :role)
              and (:status is null or u.status = :status)
            """)
    Page<User> searchUsers(@Param("search") String search, @Param("role") String role,
                           @Param("status") Boolean status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where upper(u.username) = upper(:login)")
    Optional<User> lockByUsername(@Param("login") String login);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where upper(u.email) = upper(:login)")
    Optional<User> lockByEmail(@Param("login") String login);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.userId = :id")
    Optional<User> lockById(@Param("id") Long id);
}
