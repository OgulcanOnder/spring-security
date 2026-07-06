package com.ogulcanonder.spring_security.dto.request;

public record DtoLoginRequest(
        String email,
        String password
) {
}
