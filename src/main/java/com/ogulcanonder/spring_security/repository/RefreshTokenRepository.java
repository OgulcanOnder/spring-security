package com.ogulcanonder.spring_security.repository;

import com.ogulcanonder.spring_security.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken>findByEmail(String email);

    @Modifying
    @Transactional
    @Query("DELETE FROM RefreshToken r WHERE r.email=:email")
    int deleteRefreshTokenByEmail(String email);

    @Modifying
    @Transactional
    @Query("DELETE FROM RefreshToken r WHERE r.expirationDate<:now")
    void deleteAllByExpirationDate(@Param("now") LocalDateTime now);
}
