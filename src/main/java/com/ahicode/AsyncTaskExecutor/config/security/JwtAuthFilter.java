package com.ahicode.AsyncTaskExecutor.config.security;

import com.ahicode.AsyncTaskExecutor.config.web.PublicPathsConfig;
import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.service.cookie.CookieService;
import com.ahicode.AsyncTaskExecutor.service.jwt.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String ACCESS_TOKEN_COOKIE = "accessToken";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final int BEARER_PREFIX_LENGTH = BEARER_PREFIX.length();

    private final PublicPathsConfig allowedPaths;
    private final CookieService cookieService;
    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();

        if (isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String accessToken = extractAccessToken(request);

            if (isAccessTokenMissingOrExpired(accessToken)) {
                throw new AppException("Access token expired or missing", HttpStatus.UNAUTHORIZED);
            } else {
                handleValidAccessToken(accessToken);
            }

            filterChain.doFilter(request, response);
        } catch (AppException e) {
            SecurityContextHolder.clearContext();
            response.sendError(e.getHttpStatus().value(), e.getMessage());
        }
    }

    private boolean isPublicPath(String path) {
        return allowedPaths.getAllowedPaths().contains(path);
    }

    private String extractAccessToken(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            return authHeader.substring(BEARER_PREFIX_LENGTH);
        }
        return cookieService.extractTokenFromCookie(request, ACCESS_TOKEN_COOKIE);
    }

    private boolean isAccessTokenMissingOrExpired(String accessToken) {
        return accessToken == null || jwtService.isAccessTokenExpired(accessToken);
    }

    private void handleValidAccessToken(String accessToken) {
        if (!jwtService.isAccessTokenValid(accessToken)) {
            log.warn("Invalid access token");
            throw new AppException("Access token is invalid", HttpStatus.UNAUTHORIZED);
        }
        authenticateUser(accessToken);
    }

    private void authenticateUser(String accessToken) {
        try {
            SecurityContextHolder.getContext()
                    .setAuthentication(jwtService.authenticateAccessToken(accessToken));
            log.info("User authenticated successfully");
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            log.warn("Authentication failed: {}", e.getMessage());
            throw new AppException("Authentication failed", HttpStatus.UNAUTHORIZED);
        }
    }
}
