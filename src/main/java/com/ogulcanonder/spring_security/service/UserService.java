package com.ogulcanonder.spring_security.service;

import com.ogulcanonder.spring_security.config.PasswordEncoderConfig;
import com.ogulcanonder.spring_security.entity.User;
import com.ogulcanonder.spring_security.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoderConfig passwordEncoderConfig;

    public UserService(UserRepository userRepository, PasswordEncoderConfig passwordEncoderConfig) {
        this.userRepository = userRepository;
        this.passwordEncoderConfig = passwordEncoderConfig;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);

    }

    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoderConfig.passwordEncoder().encode(newPassword));
        userRepository.save(user);
    }


}
