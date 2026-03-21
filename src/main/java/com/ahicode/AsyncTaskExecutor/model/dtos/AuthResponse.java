package com.ahicode.AsyncTaskExecutor.model.dtos;

public record AuthResponse(
        UserResponse userResponse,
        String accessToken,
        String refreshToken
) {

}
