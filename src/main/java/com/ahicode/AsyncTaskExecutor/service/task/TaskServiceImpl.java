package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.exception.TaskExecutionException;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.ahicode.AsyncTaskExecutor.repositories.TaskRepository;
import com.ahicode.AsyncTaskExecutor.service.handlers.TaskHandler;
import com.ahicode.AsyncTaskExecutor.service.mapper.TaskMapper;
import com.ahicode.AsyncTaskExecutor.service.validation.UserValidationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    private final Map<TaskType, TaskHandler> handlerMap;
    private final TaskRepository taskRepository;
    private final UserValidationService userValidationService;
    private final Executor taskExecutor;
    private final TaskMapper taskMapper;

    public TaskServiceImpl(
            TaskRepository repository, Executor executor, UserValidationService userValidationService,
            TaskMapper taskMapper, List<TaskHandler> handlers
    ) {
        this.userValidationService = userValidationService;
        this.taskRepository = repository;
        this.taskExecutor = executor;
        this.taskMapper = taskMapper;

        this.handlerMap = handlers.stream().collect(Collectors.toMap(
                TaskHandler::getTaskType, Function.identity()
        ));
    }

    @Override
    public TaskResponse<?> createTask(UUID publicId, TaskRequest<?> requestBody) {
        TaskHandler handler = handlerMap.get(requestBody.getType());
        if (handler == null) {
            throw new TaskExecutionException("Task type is not defined", Thread.currentThread().getName());
        }

        Object params = requestBody.getParams();

        Long userId = userValidationService.getUserIdByPublicId(publicId);

        TaskEntity task = taskMapper.toEntity(requestBody);
        task.setUserId(userId);
        task.setCreateAt(LocalDateTime.now());
        task.setStatus(TaskStatus.PENDING);

        Runnable taskRunnable = handler.createRunnable(task.getTaskUuid(), params);

        TaskEntity savedTask;

        try {
            // try to execute task
            // set to task PROCESSING status
            // save task in db
            taskExecutor.execute(taskRunnable);
            task.setStatus(TaskStatus.PROCESSING);
            task.setStartTime(LocalDateTime.now());
            savedTask = taskRepository.save(task);

        } catch (RejectedExecutionException e) {
            // if queue in executor is full
            // set to task PENDING status
            // save task in db
            savedTask = taskRepository.save(task);
        }

        return handler.createResponse(
                savedTask.getTaskUuid(),
                savedTask.getCreateAt(),
                savedTask.getStartTime(),
                savedTask.getStatus(),
                params
        );
    }
}
