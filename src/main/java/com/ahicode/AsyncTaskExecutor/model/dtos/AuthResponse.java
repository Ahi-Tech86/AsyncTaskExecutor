package com.ahicode.AsyncTaskExecutor.model.dtos;

public record AuthResponse(
        UserDto userDto,
        String accessToken,
        String refreshToken
) {

}
