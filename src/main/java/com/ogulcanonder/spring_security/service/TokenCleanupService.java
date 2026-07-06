package com.ogulcanonder.spring_security.service;

import com.ogulcanonder.spring_security.repository.PasswordResetTokenRepository;
import com.ogulcanonder.spring_security.repository.RefreshTokenRepository;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@EnableScheduling
public class TokenCleanupService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    public TokenCleanupService(RefreshTokenRepository refreshTokenRepository, PasswordResetTokenRepository passwordResetTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
    }

    private static final long REFRESH_TOKEN_QUERY_TIME=604800000L;
    private static final long PASSWORD_RESET_TOKEN_QUERY_TIME=86400000L;

    @Scheduled(fixedDelay=REFRESH_TOKEN_QUERY_TIME)
    private void removeRefreshToken(){
        refreshTokenRepository.deleteAllByExpirationDate(LocalDateTime.now());
    }

    @Scheduled(fixedDelay=PASSWORD_RESET_TOKEN_QUERY_TIME)
    private void removePasswordResetToken(){
        passwordResetTokenRepository.deleteAllByExpiresAt(LocalDateTime.now());
    }
}
