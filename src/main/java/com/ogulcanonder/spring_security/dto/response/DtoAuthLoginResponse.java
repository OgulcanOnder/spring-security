package com.ogulcanonder.spring_security.dto.response;

public record DtoAuthLoginResponse(
        String accessToken,
        String refreshToken
) {
}
