package com.ogulcanonder.spring_security.listener;

import com.ogulcanonder.spring_security.event.PasswordChangeEvent;
import com.ogulcanonder.spring_security.service.JwtService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JwtTokenRevokeListener {
    private final JwtService jwtService;

    public JwtTokenRevokeListener(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Async
    @EventListener
    @Transactional
    public void passwordChange(PasswordChangeEvent event) {
        jwtService.revokeRefreshTokenByEmail(event.email());
    }
}
