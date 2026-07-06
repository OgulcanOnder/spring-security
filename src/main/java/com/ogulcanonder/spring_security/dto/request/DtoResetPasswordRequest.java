package com.ogulcanonder.spring_security.dto.request;

public record DtoResetPasswordRequest(
        String token,
        String newPassword
) {
}
