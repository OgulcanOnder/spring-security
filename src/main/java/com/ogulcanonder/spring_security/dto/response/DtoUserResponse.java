package com.ogulcanonder.spring_security.dto.response;

import com.ogulcanonder.spring_security.roles.Role;

import java.util.Set;

public record DtoUserResponse(
        String name,
        String surname,
        String email,
        String username,
        boolean isAccountNonExpired,
        boolean isAccountNonLocked,
        boolean isCredentialsNonExpired,
        boolean isEnabled,
        Set<Role> authorities
) {
}
