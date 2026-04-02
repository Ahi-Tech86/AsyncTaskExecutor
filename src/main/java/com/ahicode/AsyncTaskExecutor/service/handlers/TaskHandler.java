package com.ahicode.AsyncTaskExecutor.service.handlers;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;

import java.time.LocalDateTime;

public interface TaskHandler {
    TaskType getTaskType();

    Runnable createRunnable(Object params);

    TaskResponse<?> createResponse(
            String id, LocalDateTime createAt, LocalDateTime startTime, TaskStatus status, Object params
    );
}
