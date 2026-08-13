package com.ogulcanonder.spring_security.event;

public record PasswordChangeEvent(
        String email
) {
}
