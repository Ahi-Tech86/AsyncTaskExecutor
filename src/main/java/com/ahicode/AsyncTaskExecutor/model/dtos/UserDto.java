package com.ahicode.AsyncTaskExecutor.model.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record UserDto(
        String email,
        String nickname,
        @JsonProperty("create_at")
        LocalDateTime createAt
) {

}
