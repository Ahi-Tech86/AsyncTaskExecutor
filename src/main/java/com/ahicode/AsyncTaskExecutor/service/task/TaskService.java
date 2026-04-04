package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;

import java.util.UUID;

public interface TaskService {
    TaskResponse<?> createTask(UUID userId, TaskRequest<?> requestBody);
}
