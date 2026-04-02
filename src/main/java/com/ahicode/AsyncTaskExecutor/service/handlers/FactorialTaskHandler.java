package com.ahicode.AsyncTaskExecutor.service.handlers;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FactorialParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.FactorialTaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.ahicode.AsyncTaskExecutor.service.task.TaskRunnableFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class FactorialTaskHandler implements TaskHandler {

    private final TaskRunnableFactory factory;

    @Override
    public TaskType getTaskType() {
        return TaskType.FACTORIAL;
    }

    @Override
    public Runnable createRunnable(Object params) {
        if (!(params instanceof FactorialParams)) {
            throw new IllegalArgumentException("Expected FactorialParams");
        }

        FactorialParams p = (FactorialParams) params;

        return factory.createFactorialTaskRunnable(p.n());
    }

    @Override
    public TaskResponse<?> createResponse(String id, LocalDateTime createAt, LocalDateTime startTime, TaskStatus status, Object params) {
        if (!(params instanceof FactorialParams)) {
            throw new IllegalArgumentException("Expected FactorialParams");
        }

        FactorialParams p = (FactorialParams) params;

        return new FactorialTaskResponse(id, createAt, startTime, status, null, p);
    }
}
