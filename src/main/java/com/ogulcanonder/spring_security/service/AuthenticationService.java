package com.ogulcanonder.spring_security.service;

import com.ogulcanonder.spring_security.config.PasswordEncoderConfig;
import com.ogulcanonder.spring_security.dto.request.DtoLoginRequest;
import com.ogulcanonder.spring_security.dto.request.DtoRegisterUserRequest;
import com.ogulcanonder.spring_security.dto.response.DtoAuthLoginResponse;
import com.ogulcanonder.spring_security.dto.response.DtoUserResponse;
import com.ogulcanonder.spring_security.entity.User;
import com.ogulcanonder.spring_security.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(readOnly = true)
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoderConfig passwordEncoderConfig;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);

    public AuthenticationService(UserRepository userRepository, PasswordEncoderConfig passwordEncoderConfig,
                                 JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoderConfig = passwordEncoderConfig;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;

    }

    @Transactional
    public DtoUserResponse register(DtoRegisterUserRequest dtoRegisterUserRequest) {
        User user = User.builder()
                .name(dtoRegisterUserRequest.name())
                .surname(dtoRegisterUserRequest.surname())
                .email(dtoRegisterUserRequest.email())
                .username(dtoRegisterUserRequest.username())
                .password(passwordEncoderConfig.passwordEncoder().encode(dtoRegisterUserRequest.password()))
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .authorities(dtoRegisterUserRequest.authorities())
                .build();
        userRepository.save(user);
        return new DtoUserResponse(user.getName(), user.getSurname(), user.getEmail(),
                user.getUsername(), user.isAccountNonExpired(), user.isAccountNonLocked(),
                user.isCredentialsNonExpired(), user.isEnabled(), user.getAuthorities());
    }

    @Transactional
    public DtoAuthLoginResponse login(DtoLoginRequest dtoLoginRequest) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                dtoLoginRequest.email(), dtoLoginRequest.password()));
        if (authentication.isAuthenticated()) {
            String accessToken = jwtService.generateAccessToken(dtoLoginRequest.email());
            String refreshToken = jwtService.generateRefreshToken(dtoLoginRequest.email());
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
            return jwtService.generateAccessToken(email);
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
