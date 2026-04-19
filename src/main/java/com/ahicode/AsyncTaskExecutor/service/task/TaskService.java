package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface TaskService {
    TaskResponse<?> createTask(UUID userId, TaskRequest<?> requestBody);
    List<TaskResponse<?>> createBatchTasks(UUID userId, List<TaskRequest<?>> requests);
    TaskResponse<?> getTaskById(UUID userId, UUID taskUuid);
    Page<TaskResponse<?>> getTasks(UUID userUuid, String status, Pageable pageable);
    TaskResponse<?> cancelTask(UUID userUuid, String taskUuid);
}
