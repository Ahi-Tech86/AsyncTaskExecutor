package com.ahicode.AsyncTaskExecutor.service;

import com.ahicode.AsyncTaskExecutor.model.dtos.AuthResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.LoginRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.RegisterRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.UserDto;

public interface AuthService {
    UserDto register(RegisterRequest requestBody);
    AuthResponse login(LoginRequest requestBody);
}
