package com.ahicode.AsyncTaskExecutor.config.exception;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.dtos.ErrorDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ResponseBody
    @ExceptionHandler(value = {AppException.class})
    public ResponseEntity<ErrorDto> exceptionHandling(AppException exception) {
        return ResponseEntity
                .status(exception.getHttpStatus())
                .body(
                        ErrorDto.builder()
                                .message(exception.getMessage())
                                .timestamp(exception.getTimestamp())
                                .build()
                );
    }
}
