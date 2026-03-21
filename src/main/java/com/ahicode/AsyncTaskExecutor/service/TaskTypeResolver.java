package com.ahicode.AsyncTaskExecutor.service;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.FactorialTask;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.FibonacciTask;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.PrimeSieveTask;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.TaskRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class TaskTypeResolver {

    public String resolveType(TaskRequest<?> request) {
        if (request instanceof FactorialTask) return "factorial";
        if (request instanceof FibonacciTask) return "fibonacci";
        if (request instanceof PrimeSieveTask) return "prime_sieve";
        throw new AppException("Unknown task type", HttpStatus.BAD_REQUEST);
    }
}
