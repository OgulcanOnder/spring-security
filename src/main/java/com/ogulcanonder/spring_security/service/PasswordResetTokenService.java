package com.ogulcanonder.spring_security.service;

import com.ogulcanonder.spring_security.dto.request.DtoResetPasswordRequest;
import com.ogulcanonder.spring_security.entity.PasswordResetToken;
import com.ogulcanonder.spring_security.event.PasswordChangeEvent;
import com.ogulcanonder.spring_security.repository.PasswordResetTokenRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class PasswordResetTokenService {

    private final UserService userService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JavaMailSender javaMailSender;
    private final ApplicationEventPublisher applicationEventPublisher;

    public PasswordResetTokenService(UserService userService, PasswordResetTokenRepository passwordResetTokenRepository,
                                     JavaMailSender javaMailSender,
                                     ApplicationEventPublisher applicationEventPublisher) {
        this.userService = userService;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.javaMailSender = javaMailSender;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
    private static final String PASSWORD_RESET_URL = "http://localhost:8080/api/v1/users/reset-password?token=";

    public String makeResetToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return encoder.encodeToString(randomBytes);
    }

    public void processRequest(String email) {
        userService.findByEmail(email).ifPresent(dbUser -> {
            if (ObjectUtils.isEmpty(dbUser)) {
                return;
            }
            String token = makeResetToken();
            PasswordResetToken passwordResetToken = new PasswordResetToken();
            passwordResetToken.setToken(token);
            passwordResetToken.setUser(dbUser);
            passwordResetToken.setExpiresAt(LocalDateTime.now().plusMinutes(15));
            passwordResetTokenRepository.save(passwordResetToken);
            sendEmail(dbUser.getEmail(), token);
        });
    }

    private void sendEmail(String email, String token) {
        String resetUrl = PASSWORD_RESET_URL + token;
        String body = "Click the link below to reset your password.\n" + resetUrl;
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(email);
        mailMessage.setSubject("Password Reset");
        mailMessage.setText(body);
        javaMailSender.send(mailMessage);
    }

    public void resetPassword(DtoResetPasswordRequest dtoResetPasswordRequest) {
        PasswordResetToken token = passwordResetTokenRepository.findByToken(dtoResetPasswordRequest.token())
                .orElseThrow(() -> new RuntimeException("Invalid token"));
        if (token.isExpired()) {
            throw new RuntimeException("Token expired");
        }
        userService.resetPassword(token.getUser(), dtoResetPasswordRequest.newPassword());
        passwordResetTokenRepository.delete(token);
        applicationEventPublisher.publishEvent(new PasswordChangeEvent(token.getUser().getEmail()));
    }
}
