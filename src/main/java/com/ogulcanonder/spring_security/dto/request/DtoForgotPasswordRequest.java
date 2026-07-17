package com.ogulcanonder.spring_security.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DtoForgotPasswordRequest(
        @NotBlank(message = "Email cannot be blank")
        String email
) {
}
