package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.FactorialTaskRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.FibonacciTaskRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.PrimeSieveTaskRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class TaskTypeResolver {

    public String resolveType(TaskRequest<?> request) {
        if (request instanceof FactorialTaskRequest) return "factorial";
        if (request instanceof FibonacciTaskRequest) return "fibonacci";
        if (request instanceof PrimeSieveTaskRequest) return "prime_sieve";
        throw new AppException("Unknown task type", HttpStatus.BAD_REQUEST);
    }
}
