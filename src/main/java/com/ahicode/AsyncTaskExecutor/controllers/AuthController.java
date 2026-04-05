package com.ahicode.AsyncTaskExecutor.controllers;

import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.LoginRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserResponse;
import com.ahicode.AsyncTaskExecutor.service.auth.AuthService;
import com.ahicode.AsyncTaskExecutor.service.cookie.CookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final CookieService cookieService;
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest requestBody) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(requestBody));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(HttpServletResponse response, @Valid @RequestBody LoginRequest requestBody) {
        AuthResponse authResponse = authService.login(requestBody);

        response.addCookie(cookieService.createRefreshTokenCookie(authResponse.refreshToken()));
        response.addCookie(cookieService.createAccessTokenCookie(authResponse.accessToken()));

        return ResponseEntity.ok(authResponse.userResponse());
    }

    @PostMapping("/refresh")
    public ResponseEntity<Void> refreshAccessToken(HttpServletRequest request, HttpServletResponse response) {
        authService.refreshAccessToken(request, response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        response.addCookie(cookieService.createEmptyRefreshTokenCookie());
        response.addCookie(cookieService.createEmptyAccessTokenCookie());
        return ResponseEntity.noContent().build();
    }
}
