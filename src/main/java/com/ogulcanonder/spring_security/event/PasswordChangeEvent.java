package com.ogulcanonder.spring_security.event;

public record JwtTokenRevokeEvent(
        String email
) {
}
