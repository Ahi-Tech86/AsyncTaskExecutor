package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.exception.TaskExecutionException;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.ahicode.AsyncTaskExecutor.service.handlers.TaskHandler;
import com.ahicode.AsyncTaskExecutor.service.mapper.TaskMapper;
import com.ahicode.AsyncTaskExecutor.service.validation.UserValidationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskServiceImpl implements TaskService {

    private final TaskExecutionTracker executionTracker;
    private final Map<TaskType, TaskHandler> handlerMap;
    private final TaskTransactionalService txService;
    private final UserValidationService validationService;
    private final ExecutorService taskExecutor;
    private final TaskMapper taskMapper;

    public TaskServiceImpl(
            ExecutorService executor, UserValidationService validationService,
            TaskTransactionalService txService, TaskMapper taskMapper, List<TaskHandler> handlers,
            TaskExecutionTracker executionTracker
    ) {
        this.validationService = validationService;
        this.executionTracker = executionTracker;
        this.taskExecutor = executor;
        this.taskMapper = taskMapper;
        this.txService = txService;

        this.handlerMap = handlers.stream().collect(Collectors.toMap(
                TaskHandler::getTaskType, Function.identity()
        ));
    }

    @Override
    public TaskResponse<?> createTask(UUID userUuid, TaskRequest<?> requestBody) {
        TaskHandler handler = handlerMap.get(requestBody.getType());
        if (handler == null) {
            throw new TaskExecutionException("Task type is not defined", Thread.currentThread().getName());
        }

        Object params = requestBody.getParams();
        Long userId = validationService.getUserIdByPublicId(userUuid);

        TaskEntity task = taskMapper.toEntity(requestBody);
        task.setUserId(userId);
        task.setCreateAt(LocalDateTime.now());
        task.setStatus(TaskStatus.PENDING);

        TaskEntity savedTask = txService.saveAsPending(task);

        Runnable originalRunnable = handler.createRunnable(task.getTaskUuid(), params);

        Runnable wrapperRunnable = () -> {
            try {
                originalRunnable.run();
            } finally {
                executionTracker.unregister(task.getTaskUuid());
            }
        };

        try {
            Future<?> future = taskExecutor.submit(wrapperRunnable);
            executionTracker.register(task.getTaskUuid(), future);
            txService.updateToProcessing(task.getTaskUuid());
        } catch (RejectedExecutionException e) {
            log.warn("Task {} rejected, queue is full. Will retry later", task.getTaskUuid());
        } catch (Exception e) {
            log.error("Unexpected error while submitting task {}", task.getTaskUuid(), e);
        }

        return handler.createResponse(
                savedTask.getTaskUuid(),
                savedTask.getCreateAt(),
                savedTask.getStartTime(),
                savedTask.getCompletedAt(),
                savedTask.getStatus(),
                params
        );
    }

    @Override
    public List<TaskResponse<?>> createBatchTasks(UUID userUuid, List<TaskRequest<?>> requests) {
        Long userId = validationService.getUserIdByPublicId(userUuid);
        LocalDateTime now = LocalDateTime.now();

        for (TaskRequest<?> req : requests) {
            if (!handlerMap.containsKey(req.getType())) {
                throw new TaskExecutionException("Task type is not defined " + req.getType(), Thread.currentThread().getName());
            }
        }

        List<TaskEntity> entities = new ArrayList<>(requests.size());
        Map<UUID, Object> paramsMap = new HashMap<>();

        for (TaskRequest<?> req : requests) {
            TaskEntity task = taskMapper.toEntity(req);
            task.setUserId(userId);
            task.setCreateAt(now);
            task.setStatus(TaskStatus.PENDING);

            entities.add(task);
            paramsMap.put(task.getTaskUuid(), req.getParams());
        }

        txService.saveBatchTasks(entities);

        List<TaskResponse<?>> responses = new ArrayList<>(entities.size());

        for (TaskEntity savedTask : entities) {
            Runnable originalRunnable = handlerMap.get(savedTask.getType())
                    .createRunnable(savedTask.getTaskUuid(), paramsMap.get(savedTask.getTaskUuid()));

            Runnable wrapperRunnable = () -> {
                try {
                    originalRunnable.run();
                } finally {
                    executionTracker.unregister(savedTask.getTaskUuid());
                }
            };

            try {
                Future<?> future = taskExecutor.submit(wrapperRunnable);
                executionTracker.register(savedTask.getTaskUuid(), future);
                txService.updateToProcessing(savedTask.getTaskUuid());
            } catch (RejectedExecutionException e) {
                log.warn("Task {} rejected, queue is full.", savedTask.getTaskUuid());
            } catch (Exception e) {
                log.error("Failed to submit task {}", savedTask.getTaskUuid(), e);
            }

            TaskHandler handler = handlerMap.get(savedTask.getType());
            responses.add(handler.createResponse(
                    savedTask.getTaskUuid(),
                    savedTask.getCreateAt(),
                    savedTask.getStartTime(),
                    savedTask.getCompletedAt(),
                    savedTask.getStatus(),
                    paramsMap.get(savedTask.getTaskUuid())
            ));
        }

        return responses;
    }

    @Override
    public TaskResponse<?> getTaskById(UUID userUuid, UUID taskUuid) {
        Long userId = validationService.getUserIdByPublicId(userUuid);

        TaskEntity task = txService.findTaskByUuidAndUserId(taskUuid, userId);

        return taskMapper.toResponse(task);
    }

    @Override
    public Page<TaskResponse<?>> getTasks(UUID userUuid, String status, Pageable pageable) {
        Long userId = validationService.getUserIdByPublicId(userUuid);

        Page<TaskEntity> tasksPage;
        if (status == null) {
            tasksPage = txService.findTasksByUserId(userId, pageable);
        } else {
            TaskStatus enumStatus;
            try {
                enumStatus = TaskStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new AppException("Invalid status value", HttpStatus.BAD_REQUEST);
            }

            tasksPage = txService.findTasksByUserIdAndStatus(userId, enumStatus, pageable);
        }

        return tasksPage.map(taskMapper::toResponse);
    }

    @Override
    public TaskResponse<?> cancelTask(UUID userUuid, String taskStringUuid) {
        UUID taskUuid;
        try {
            taskUuid = UUID.fromString(taskStringUuid);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid UUID format: {}", taskStringUuid);
            throw new AppException("Invalid task UUID format", HttpStatus.BAD_REQUEST);
        }

        Long userId = validationService.getUserIdByPublicId(userUuid);

        boolean isCanceled = executionTracker.cancel(taskUuid);
        if (isCanceled) {
            log.info("Task {} was successfully canceled", taskUuid);
        } else {
            log.info("Task {} could not be cancelled (maybe already done)", taskUuid);
            throw new AppException("Task not found or already completed", HttpStatus.NOT_FOUND);
        }

        TaskEntity taskEntity = txService.findTaskByUuidAndUserId(taskUuid, userId);
        taskEntity.setStatus(TaskStatus.CANCELLED);

        return taskMapper.toResponse(taskEntity);
    }
}
