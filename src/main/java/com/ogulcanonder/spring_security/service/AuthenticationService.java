package com.ogulcanonder.spring_security.service;

import com.ogulcanonder.spring_security.dto.request.DtoLoginRequest;
import com.ogulcanonder.spring_security.dto.request.DtoRegisterUserRequest;
import com.ogulcanonder.spring_security.dto.response.DtoAuthLoginResponse;
import com.ogulcanonder.spring_security.dto.response.DtoUserResponse;
import com.ogulcanonder.spring_security.entity.User;
import com.ogulcanonder.spring_security.roles.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class AuthenticationService {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;
    private final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);

    public AuthenticationService(UserService userService, PasswordEncoder passwordEncoder,
                                 JwtService jwtService, AuthenticationManager authenticationManager, UserDetailsServiceImpl userDetailsService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public DtoUserResponse register(DtoRegisterUserRequest dtoRegisterUserRequest) {
        if (userService.existsByEmail(dtoRegisterUserRequest.email())) {
            throw new BadCredentialsException("Email already exists");
        }
        if (userService.existsByUsername(dtoRegisterUserRequest.username())) {
            throw new BadCredentialsException("Username already exists");
        }
        User user = User.builder()
                .name(dtoRegisterUserRequest.name())
                .surname(dtoRegisterUserRequest.surname())
                .email(dtoRegisterUserRequest.email())
                .username(dtoRegisterUserRequest.username())
                .password(passwordEncoder.encode(dtoRegisterUserRequest.password()))
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .authorities(Set.of(Role.ROLE_USER))
                .build();
        userService.create(user);
        return new DtoUserResponse(user.getName(), user.getSurname(), user.getEmail(),
                user.getUsername(), user.isAccountNonExpired(), user.isAccountNonLocked(),
                user.isCredentialsNonExpired(), user.isEnabled(), user.getAuthorities());
    }

    @Transactional
    public DtoAuthLoginResponse login(DtoLoginRequest dtoLoginRequest) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                dtoLoginRequest.email(), dtoLoginRequest.password()));
        if (authentication.isAuthenticated()) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(dtoLoginRequest.email());
            String accessToken = jwtService.generateAccessToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);
            return new DtoAuthLoginResponse(accessToken, refreshToken);
        }
        logger.error("Invalid email or password");
        throw new BadCredentialsException("Invalid email or password");
    }

    public String refreshToken(String refreshToken) {
        String token = refreshToken.substring(7);
        String email = jwtService.extractAllClaims(token).getSubject();
        String storedToken = jwtService.getRefreshToken(email);
        if (storedToken.equals(token)) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);
            return jwtService.generateAccessToken(userDetails);
        }
        throw new RuntimeException("Invalid refresh token");
    }

    @Transactional
    public String logout(String authHeader) {
        String token = authHeader.substring(7);
        jwtService.logout(token);
        return "Logged out";
    }
}
