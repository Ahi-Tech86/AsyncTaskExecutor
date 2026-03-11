package com.ahicode.AsyncTaskExecutor.model.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UserDto(
        String email,
        String nickname,
        @JsonProperty("create_at")
        LocalDateTime createAt
) {

}
