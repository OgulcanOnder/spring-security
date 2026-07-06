package com.ogulcanonder.spring_security.controller;

import com.ogulcanonder.spring_security.dto.request.DtoForgotPasswordRequest;
import com.ogulcanonder.spring_security.dto.request.DtoLoginRequest;
import com.ogulcanonder.spring_security.dto.request.DtoRegisterUserRequest;
import com.ogulcanonder.spring_security.dto.request.DtoResetPasswordRequest;
import com.ogulcanonder.spring_security.dto.response.DtoAuthLoginResponse;
import com.ogulcanonder.spring_security.dto.response.DtoUserResponse;
import com.ogulcanonder.spring_security.service.AuthenticationService;
import com.ogulcanonder.spring_security.service.PasswordResetTokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final AuthenticationService authenticationService;
    private final PasswordResetTokenService passwordResetTokenService;

    public UserController(AuthenticationService authenticationService, PasswordResetTokenService passwordResetTokenService) {
        this.authenticationService = authenticationService;
        this.passwordResetTokenService = passwordResetTokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<DtoUserResponse> register(@Valid @RequestBody DtoRegisterUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authenticationService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<DtoAuthLoginResponse> login(@RequestBody DtoLoginRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(authenticationService.login(request));
    }

    @PostMapping("/refresh")
    public String refreshToken(@RequestHeader("Authorization") String authHeader) {
        return authenticationService.refreshToken(authHeader);
    }

    @PostMapping("/logout")
    public String logout(@RequestHeader("Authorization") String authHeader) {
        return authenticationService.logout(authHeader);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody DtoForgotPasswordRequest request) {
        passwordResetTokenService.processRequest(request.email());
        return ResponseEntity.ok("If the email is registered,you will get a reset link");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String>resetPassword(@RequestBody DtoResetPasswordRequest request) {
        passwordResetTokenService.resetPassword(request);
        return ResponseEntity.status(HttpStatus.OK).body("Reset Password Successful");
    }

    @GetMapping("/admin")
    public String adminResponse() {
        return "Welcome Admin Page!";
    }

    @GetMapping("/user")
    public String userResponse() {
        return "Welcome User Page!";
    }

    @GetMapping("/moderator")
    public String moderatorResponse() {
        return "Welcome Moderator Page!";
    }

}
