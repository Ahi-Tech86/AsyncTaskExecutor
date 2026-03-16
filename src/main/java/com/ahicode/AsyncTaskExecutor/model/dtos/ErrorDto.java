package com.ahicode.AsyncTaskExecutor.model.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ErrorDto(
        @JsonProperty("message")
        String message,

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy  HH:mm:ss")
        @JsonProperty("timestamp")
        LocalDateTime timestamp
) {

}
