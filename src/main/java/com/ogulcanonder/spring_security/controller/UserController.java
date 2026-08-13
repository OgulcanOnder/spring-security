package com.ogulcanonder.spring_security.controller;

import com.ogulcanonder.spring_security.dto.request.*;
import com.ogulcanonder.spring_security.dto.response.DtoAuthLoginResponse;
import com.ogulcanonder.spring_security.dto.response.DtoUserResponse;
import com.ogulcanonder.spring_security.service.AuthenticationService;
import com.ogulcanonder.spring_security.service.PasswordResetTokenService;
import com.ogulcanonder.spring_security.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final AuthenticationService authenticationService;
    private final PasswordResetTokenService passwordResetTokenService;
    private final UserService userService;

    public UserController(AuthenticationService authenticationService, PasswordResetTokenService passwordResetTokenService, UserService userService) {
        this.authenticationService = authenticationService;
        this.passwordResetTokenService = passwordResetTokenService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<DtoUserResponse> register(@Valid @RequestBody DtoRegisterUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authenticationService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<DtoAuthLoginResponse> login(@Valid @RequestBody DtoLoginRequest request) {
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
    public ResponseEntity<String> forgotPassword(@Valid @RequestBody DtoForgotPasswordRequest request) {
        passwordResetTokenService.processRequest(request.email());
        return ResponseEntity.ok("If the email is registered,you will get a reset link");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody DtoResetPasswordRequest request) {
        passwordResetTokenService.resetPassword(request);
        return ResponseEntity.status(HttpStatus.OK).body("Reset Password Successful");
    }

    @PutMapping("/update-password")
    public ResponseEntity<Void> updatePassword(@AuthenticationPrincipal UserDetails userDetails,
                                               @Valid @RequestBody DtoUpdatePasswordRequest request) {
        userService.updatePassword(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.OK).build();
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
