package com.ogulcanonder.spring_security.service;

import com.ogulcanonder.spring_security.entity.RefreshToken;
import com.ogulcanonder.spring_security.repository.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class JwtService {
    @Value("${jwt.key}")
    private String JWT_KEY;

    private static final long ACCESS_TOKEN_EXPIRATION_TIME = 900000L;
    private static final long REFRESH_TOKEN_EXPIRATION_TIME = 604800000L;

    private final RefreshTokenRepository refreshTokenRepository;

    public JwtService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", userDetails.getUsername());
        claims.put("roles", userDetails.getAuthorities());
        return createToken(claims, userDetails.getUsername(), ACCESS_TOKEN_EXPIRATION_TIME);
    }

    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", userDetails.getUsername());
        claims.put("roles", userDetails.getAuthorities());
        String refreshToken = createToken(claims, userDetails.getUsername(), REFRESH_TOKEN_EXPIRATION_TIME);
        saveRefreshToken(userDetails.getUsername(), refreshToken, REFRESH_TOKEN_EXPIRATION_TIME);
        return refreshToken;
    }

    public String getRefreshToken(String email) {
        RefreshToken refreshToken = refreshTokenRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Refresh token not found"));
        return refreshToken.getRefreshToken();
    }

    public void saveRefreshToken(String email, String refreshToken, long expiration) {
        RefreshToken saveRefreshToken = refreshTokenRepository.findByEmail(email)
                .orElseGet(RefreshToken::new);
        saveRefreshToken.setEmail(email);
        saveRefreshToken.setRefreshToken(refreshToken);
        LocalDateTime expiresAt = LocalDateTime.now().plus(Duration.ofMillis(expiration));
        saveRefreshToken.setExpirationDate(expiresAt);
        refreshTokenRepository.save(saveRefreshToken);
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        String email = extractAllClaims(token).getSubject();
        Date expiration = extractAllClaims(token).getExpiration();
        return userDetails.getUsername().equals(email) && expiration.after(new Date());
    }

    @Transactional
    public void logout(String token) {
        String email = extractAllClaims(token).getSubject();
        int deletedRow = refreshTokenRepository.deleteRefreshTokenByEmail(email);
        if (deletedRow == 0) {
            throw new BadCredentialsException("Invalid refresh token");
        }
    }

    @Transactional
    public void revokeRefreshTokenByEmail(String email) {
        refreshTokenRepository.deleteRefreshTokenByEmail(email);
    }

    private SecretKey getSecretKey() {
        byte[] secretKey = Decoders.BASE64.decode(JWT_KEY);
        return Keys.hmacShaKeyFor(secretKey);
    }

    private String createToken(Map<String, Object> claims, String email, long expireTime) {
        return Jwts.builder()
                .claims(claims)
                .subject(email)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expireTime))
                .signWith(getSecretKey(), Jwts.SIG.HS256)
                .compact();
    }
}
