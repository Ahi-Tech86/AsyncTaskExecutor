package com.ahicode.AsyncTaskExecutor.controllers;

import com.ahicode.AsyncTaskExecutor.model.dtos.LoginRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserDto;
import com.ahicode.AsyncTaskExecutor.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public UserDto register(@Valid @RequestBody RegisterRequest requestBody) {
        return authService.register(requestBody);
    }

    @PostMapping("/login")
    public UserDto login(@Valid @RequestBody LoginRequest requestBody) {
        return authService.login(requestBody).userDto();
    }

    @PostMapping("/refresh")
    public String refreshToken() {
        return "refresh";
    }

    @PostMapping("/logout")
    public String logout() {
        return "logout";
    }
}
