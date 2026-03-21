package com.ahicode.AsyncTaskExecutor.service.auth;

import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.LoginRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest requestBody);
    AuthResponse login(LoginRequest requestBody);
}
