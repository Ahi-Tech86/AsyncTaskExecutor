package com.ahicode.AsyncTaskExecutor.service.handlers;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;

import java.time.LocalDateTime;
import java.util.UUID;

public interface TaskHandler {
    TaskType getTaskType();

    Runnable createRunnable(UUID taskUuid, Object params);

    TaskResponse<?> createResponse(
            UUID uuid, LocalDateTime createAt, LocalDateTime startTime,
            LocalDateTime completedAt, TaskStatus status, Object params
    );
}
