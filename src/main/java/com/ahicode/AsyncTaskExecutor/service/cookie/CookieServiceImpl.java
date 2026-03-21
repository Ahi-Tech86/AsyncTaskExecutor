package com.ahicode.AsyncTaskExecutor.service.cookie;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.WebUtils;

@Service
public class CookieServiceImpl implements CookieService {

    @Value("${application.security.jwt.refresh-token.expiration}")
    private Long refreshTokenExpirationMs;
    @Value("${application.security.jwt.access-token.expiration}")
    private Long accessTokenExpirationMs;

    private static final String ACCESS_TOKEN_COOKIE_NAME = "accessToken";
    private static final String REFRESH_TOKEN_COOKIE_NAME = "refreshToken";

    @Override
    public Cookie createAccessTokenCookie(String token) {
        return createCookie(ACCESS_TOKEN_COOKIE_NAME, token, accessTokenExpirationMs);
    }

    @Override
    public Cookie createRefreshTokenCookie(String token) {
        return createCookie(REFRESH_TOKEN_COOKIE_NAME, token, refreshTokenExpirationMs);
    }

    @Override
    public Cookie createEmptyAccessTokenCookie() {
        return createCookie(ACCESS_TOKEN_COOKIE_NAME, "", 0);
    }

    @Override
    public Cookie createEmptyRefreshTokenCookie() {
        return createCookie(REFRESH_TOKEN_COOKIE_NAME, "", 0);
    }

    @Override
    public String extractTokenFromCookie(HttpServletRequest request, String cookieName) {
        Cookie cookie = WebUtils.getCookie(request, cookieName);

        return (cookie != null) ? cookie.getValue() : null;
    }

    private Cookie createCookie(String name, String value, long maxAgeMilliSeconds) {
        int maxAgeSeconds = (int) maxAgeMilliSeconds / 1000;

        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(maxAgeSeconds);
        return cookie;
    }
}
