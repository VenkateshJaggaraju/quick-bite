package com.quickchaat.userservice.repo;

import com.quickchaat.userservice.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken > findByToken(String token);

    @Modifying
    @Query("update RefreshToken token set token.revoked = true where token.userId = :userId")
    void revokeAllForUser(@Param("userId") Long userId);
}
