package com.ogulcanonder.spring_security.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    private LocalDateTime expiresAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    public PasswordResetToken() {
    }

    public PasswordResetToken(Long id, User user, String token, LocalDateTime expiresAt) {
        this.id = id;
        this.user = user;
        this.token = token;
        this.expiresAt = expiresAt;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public static Builder builder() {
        return new Builder();
    }

    public PasswordResetToken(Builder builder) {
        this.token = builder.token;
        this.expiresAt = builder.expiresAt;
        this.user = builder.user;
    }

    public static class Builder {
        private String token;
        private LocalDateTime expiresAt;
        private User user;


        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public Builder expiresAt(LocalDateTime expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public Builder user(User user) {
            this.user = user;
            return this;
        }

        public PasswordResetToken build() {
            return new PasswordResetToken(this);
        }

    }

    public boolean isExpired() {
        return expiresAt.isBefore(LocalDateTime.now());
    }
}
