package com.ahicode.AsyncTaskExecutor.service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

public interface CookieService {
    Cookie createAccessTokenCookie(String token);
    Cookie createRefreshTokenCookie(String token);
    Cookie createEmptyAccessTokenCookie();
    Cookie createEmptyRefreshTokenCookie();
    String extractTokenFromCookie(HttpServletRequest request, String cookieName);
}
