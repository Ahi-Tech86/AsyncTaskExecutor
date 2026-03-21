package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;

public interface TaskService {
    TaskResponse<?> createTask(Long userId, TaskRequest<?> requestBody);
}
