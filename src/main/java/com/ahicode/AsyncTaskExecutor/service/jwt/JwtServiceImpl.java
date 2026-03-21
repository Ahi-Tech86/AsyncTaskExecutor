package com.ahicode.AsyncTaskExecutor.service.jwt;

import com.ahicode.AsyncTaskExecutor.config.security.JwtKeyProvider;
import com.ahicode.AsyncTaskExecutor.config.security.JwtProperties;
import com.ahicode.AsyncTaskExecutor.model.enums.JwtTokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class JwtServiceImpl implements JwtService {

    private final Long refreshTokenExpirationTime;
    private final Long accessTokenExpirationTime;
    private final Key refreshTokenSignKey;
    private final Key accessTokenSignKey;

    public JwtServiceImpl(JwtKeyProvider keyProvider, JwtProperties properties) {
        this.refreshTokenSignKey = keyProvider.getSignKey(properties.getRefreshToken().getSecretKey());
        this.accessTokenSignKey = keyProvider.getSignKey(properties.getAccessToken().getSecretKey());
        this.refreshTokenExpirationTime = properties.getRefreshToken().getExpiration();
        this.accessTokenExpirationTime = properties.getAccessToken().getExpiration();
    }

    @Override
    public Long extractUserIdFromAccessToken(String token) {
        Claims claims = extractAllClaims(token, JwtTokenType.ACCESS);

        return claims.get("id", Long.class);
    }

    @Override
    public Long extractUserIdFromRefreshToken(String token) {
        Claims claims = extractAllClaims(token, JwtTokenType.REFRESH);

        return claims.get("id", Long.class);
    }

    @Override
    public boolean isAccessTokenValid(String token) {
        return validateToken(token, JwtTokenType.ACCESS);
    }

    @Override
    public boolean isRefreshTokenValid(String token) {
        return validateToken(token, JwtTokenType.REFRESH);
    }

    @Override
    public boolean isAccessTokenExpired(String token) {
        return expirationValidate(token, JwtTokenType.ACCESS);
    }

    @Override
    public boolean isRefreshTokenExpired(String token) {
        return expirationValidate(token, JwtTokenType.REFRESH);
    }

    @Override
    public String extractEmailFromAccessToken(String token) {
        return extractAllClaims(token, JwtTokenType.ACCESS).getSubject();
    }

    @Override
    public String extractEmailFromRefreshToken(String token) {
        return extractAllClaims(token, JwtTokenType.REFRESH).getSubject();
    }

    @Override
    public Authentication authenticateAccessToken(String token) {
        return authenticatedValidation(token);
    }

    @Override
    public String generateAccessToken(Long userId, String email) {
        return generateToken(userId, email, JwtTokenType.ACCESS);
    }

    @Override
    public String generateRefreshToken(Long userId, String email) {
        return generateToken(userId, email, JwtTokenType.REFRESH);
    }

    private Key resolveSignKey(JwtTokenType tokenType) {
        return tokenType == JwtTokenType.ACCESS ? accessTokenSignKey : refreshTokenSignKey;
    }

    private Long resolveExpirationTime(JwtTokenType tokenType) {
        return tokenType == JwtTokenType.ACCESS ? accessTokenExpirationTime : refreshTokenExpirationTime;
    }

    private boolean validateToken(String token, JwtTokenType tokenType) {
        Key signKey = resolveSignKey(tokenType);
        try {
            Jwts.parserBuilder()
                    .setSigningKey(signKey)
                    .build()
                    .parseClaimsJws(token);

            return true;

        } catch (RuntimeException e) {
            log.warn("Attempt to validate token with wrong signed token {} with exception: {}", token, e.getMessage());
            return false;
        }
    }

    private Claims extractAllClaims(String token, JwtTokenType tokenType) {
        Key signKey = resolveSignKey(tokenType);
        return Jwts.parserBuilder()
                .setSigningKey(signKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private boolean expirationValidate(String token, JwtTokenType tokenType) {
        Date expirationDate = extractAllClaims(token, tokenType).getExpiration();

        try {
            return expirationDate.before(new Date());
        } catch (ExpiredJwtException e) {
            return false;
        }
    }

    private Authentication authenticatedValidation(String token) {
        Claims claims = extractAllClaims(token, JwtTokenType.ACCESS);

        String email = claims.getSubject();

        return new UsernamePasswordAuthenticationToken(email, null, Collections.emptyList());
    }

    private String generateToken(Long userId, String email, JwtTokenType tokenType) {
        Key signKey = resolveSignKey(tokenType);
        Long expirationTime = resolveExpirationTime(tokenType);

        Instant currentTime = Instant.now();
        long currentTimeMillis = currentTime.toEpochMilli();

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", userId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(email)
                .setIssuedAt(Date.from(currentTime))
                .setExpiration(new Date(currentTimeMillis + expirationTime))
                .signWith(signKey, SignatureAlgorithm.HS256)
                .compact();
    }
}
