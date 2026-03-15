package com.ahicode.AsyncTaskExecutor.config;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.service.CookieService;
import com.ahicode.AsyncTaskExecutor.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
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

    private final AllowedPathsConfig allowedPaths;
    private final CookieService cookieService;
    private final JwtService jwtService;

    @Override
    public void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        // Getting request path
        String path = request.getRequestURI();

        if (allowedPaths.getAllowedPaths().contains(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String accessToken = extractAccessToken(request);
        String refreshToken = cookieService.extractTokenFromCookie(request, "refreshToken");

        try {
            handleTokens(request, response, accessToken, refreshToken);
            filterChain.doFilter(request, response);
        } catch (AppException exception) {
            SecurityContextHolder.clearContext();
            response.sendError(exception.getHttpStatus().value(), exception.getMessage());
        }
    }

    private void handleTokens(HttpServletRequest request, HttpServletResponse response, String accessToken, String refreshToken) {
        if (refreshToken == null || !jwtService.isRefreshTokenValid(refreshToken)) {
            log.warn("An attempt was made to gain access with an invalid refresh token or missing refresh token");
            throw new AppException("The refresh token was lost or is not valid", HttpStatus.UNAUTHORIZED);
        }

        if (accessToken == null || jwtService.isAccessTokenExpired(accessToken)) {
            if (jwtService.isRefreshTokenExpired(refreshToken)) {
                log.warn("An attempt was made to gain access with an expired refresh token");
                throw new AppException("The refresh token is expired, please authorize again", HttpStatus.UNAUTHORIZED);
            }

            handleRefreshToken(response, refreshToken);
        } else {
            if (!jwtService.isAccessTokenValid(accessToken)) {
                log.warn("An attempt was made to gain access with an invalid access token");
                throw new AppException("The access token is not valid", HttpStatus.UNAUTHORIZED);
            }

            authenticateUser(accessToken);
        }
    }

    private void handleRefreshToken(HttpServletResponse response, String refreshToken) {
        Long userId = jwtService.extractUserIdFromRefreshToken(refreshToken);
        String email = jwtService.extractEmailFromRefreshToken(refreshToken);

        String newAccessToken = jwtService.generateAccessToken(userId, email);
        log.info("Generated new access token for a user with email {}", email);

        cookieService.createAccessTokenCookie(newAccessToken);
        authenticateUser(newAccessToken);
    }

    private void authenticateUser(String accessToken) {
        try {
            SecurityContextHolder.getContext()
                    .setAuthentication(jwtService.authenticateAccessToken(accessToken));
            log.info("Successful authentication occurred");
        } catch (RuntimeException e) {
            SecurityContextHolder.clearContext();
            log.warn("An error occurred during user authentication");
            throw new AppException("Authentication failed", HttpStatus.UNAUTHORIZED);
        }
    }

    private String extractAccessToken(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader != null) {
            return authHeader.substring(7);
        }

        return cookieService.extractTokenFromCookie(request, "accessToken");
    }
}
