package com.ahicode.AsyncTaskExecutor.exception;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class TaskExecutionException extends RuntimeException {

    private final String threadName;
    private final LocalDateTime timestamp;

    public TaskExecutionException(String message, String threadName) {
        super(message);
        this.threadName = threadName;
        this.timestamp = LocalDateTime.now();
    }
}
