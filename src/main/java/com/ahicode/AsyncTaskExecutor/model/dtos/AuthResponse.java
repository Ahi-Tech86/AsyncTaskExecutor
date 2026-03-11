package com.ahicode.AsyncTaskExecutor.model.dtos;

import lombok.Builder;

@Builder
public record AuthResponse(
        UserDto userDto,
        String accessToken,
        String refreshToken
) {

}
