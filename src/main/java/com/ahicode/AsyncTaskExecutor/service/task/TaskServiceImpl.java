package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.repositories.TaskRepository;
import com.ahicode.AsyncTaskExecutor.service.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskTypeResolver typeResolver;
    private final TaskRepository taskRepository;
    private final Executor taskExecutor;
    private final TaskMapper taskMapper;

    @Override
    public TaskResponse<?> createTask(Long userId, TaskRequest<?> requestBody) {
        TaskEntity task = taskMapper.toEntity(requestBody);
        task.setUserId(userId);
        task.setType(typeResolver.resolveType(requestBody));
        task.setCreateAt(LocalDateTime.now());

        try {
            // try to execute task
            // set to task PROCESSING status
            // save task in db

        } catch (RejectedExecutionException e) {
            // if queue in executor is full
            // set to task PENDING status
            // save task in db
        }

        return null;
    }
}
