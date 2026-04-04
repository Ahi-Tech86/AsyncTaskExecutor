package com.ahicode.AsyncTaskExecutor.service.jwt;

import org.springframework.security.core.Authentication;

public interface JwtService {
    String extractUserIdFromAccessToken(String token);
    String extractUserIdFromRefreshToken(String token);
    boolean isAccessTokenValid(String token);
    boolean isRefreshTokenValid(String token);
    boolean isAccessTokenExpired(String token);
    boolean isRefreshTokenExpired(String token);
    String extractEmailFromAccessToken(String token);
    String extractEmailFromRefreshToken(String token);
    Authentication authenticateAccessToken(String token);
    String generateAccessToken(String userUuid, String email);
    String generateRefreshToken(String userUuid, String email);
}
