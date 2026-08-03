package com.ogulcanonder.spring_security.service;

import com.ogulcanonder.spring_security.dto.request.DtoUpdatePasswordRequest;
import com.ogulcanonder.spring_security.entity.User;
import com.ogulcanonder.spring_security.event.PasswordChangeEvent;
import com.ogulcanonder.spring_security.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher applicationEventPublisher;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       ApplicationEventPublisher applicationEventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public void create(User user) {
        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new RuntimeException("User already exists");
        }
    }

    public void resetPassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    public void updatePassword(String email, DtoUpdatePasswordRequest dtoUpdatePasswordRequest) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if (!passwordEncoder.matches(dtoUpdatePasswordRequest.oldPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        if (!updatePasswordMatch(dtoUpdatePasswordRequest.newPassword(), dtoUpdatePasswordRequest.confirmNewPassword())) {
            throw new RuntimeException("Confirm new password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(dtoUpdatePasswordRequest.newPassword()));
        userRepository.updatePasswordByEmail(user.getEmail(), user.getPassword());
        applicationEventPublisher.publishEvent(new PasswordChangeEvent(email));
    }

    private boolean updatePasswordMatch(String newPassword, String confirmNewPassword) {
        return newPassword.equals(confirmNewPassword);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

}
