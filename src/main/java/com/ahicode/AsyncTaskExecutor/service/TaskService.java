package com.ahicode.AsyncTaskExecutor.service;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.TaskDto;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.TaskRequest;

public interface TaskService {
    TaskDto<?> createTask(Long userId, TaskRequest<?> requestBody);
}
