package com.ogulcanonder.spring_security.dto.request;

import com.ogulcanonder.spring_security.roles.Role;
import jakarta.validation.constraints.*;

import java.util.Locale;
import java.util.Set;

public record DtoRegisterUserRequest(

        @NotBlank(message = "Name cannot be blank")
        @Size(min = 3, max = 50, message = "Name must be 3-50 characters long")
        String name,

        @NotBlank(message = "Surname cannot be blank")
        @Size(min = 3, max = 50, message = "Surname must be 3-50 characters long")
        String surname,

        @NotBlank(message = "E-mail cannot be blank")
        @Email(message = "Enter a valid e-mail address")
        String email,

        @NotBlank(message = "Username cannot be blank")
        @Size(min = 3, max = 50, message = "Username must be 3-50 characters long")
        String username,

        @NotBlank(message = "Password cannot be blank")
        @Size(min = 8, message = "Password must be least 8 characters long")
        @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!*]).*$",
                message = "Password must contain at least one digit, lowercase, uppercase, and special character")
        String password,

        @NotEmpty(message = "Roles cannot be empty")
        Set<@NotNull(message = "role not null") Role> authorities


) {
    public DtoRegisterUserRequest {
        Locale trLocale = new Locale("tr", "TR");

        username = username != null ? username.trim().toLowerCase() : null;
        email = email != null ? email.trim().toLowerCase(Locale.ENGLISH) : null;

        name = name != null ? name.trim().toUpperCase(trLocale) : null;
        surname = surname != null ? surname.trim().toUpperCase(trLocale) : null;
    }
}
