package com.ogulcanonder.spring_security.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DtoForgotPasswordRequest(
        @NotBlank(message = "Email cannot be blank")
        @Size(min = 5, max = 254, message = "Email cannot max 254 characters")
        String email
) {
}
