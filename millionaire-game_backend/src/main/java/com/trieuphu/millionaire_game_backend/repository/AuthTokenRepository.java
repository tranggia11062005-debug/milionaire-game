package com.trieuphu.millionaire_game_backend.repository;

import com.trieuphu.millionaire_game_backend.entity.AuthToken;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuthTokenRepository extends JpaRepository<AuthToken, String> {
    boolean existsByTokenIdAndUser_UserIdAndUser_StatusTrueAndExpiresAtAfter(
            String tokenId, Long userId, Instant now);

    @Modifying
    @Query("delete from AuthToken token where token.tokenId = :tokenId and token.user.userId = :userId")
    void deleteSession(@Param("tokenId") String tokenId, @Param("userId") Long userId);

    @Modifying
    @Query("delete from AuthToken token where token.user.userId = :userId")
    void deleteUserSessions(@Param("userId") Long userId);
}
