package com.ahicode.AsyncTaskExecutor.unit.other;

import com.ahicode.AsyncTaskExecutor.config.exception.GlobalExceptionHandler;
import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.dtos.ErrorDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldHandleAppException() {
        AppException exception = new AppException("Test error message", HttpStatus.NOT_FOUND);

        ResponseEntity<ErrorDto> response = exceptionHandler.exceptionHandling(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Test error message", response.getBody().message());
        assertEquals(exception.getTimestamp(), response.getBody().timestamp());
    }
}
