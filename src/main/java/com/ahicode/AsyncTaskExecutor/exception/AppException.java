package com.ahicode.AsyncTaskExecutor.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Getter
public class AppException extends RuntimeException {

    private final HttpStatus httpStatus;
    private final LocalDateTime timestamp;

    public AppException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
        this.timestamp = LocalDateTime.now();
    }
}
