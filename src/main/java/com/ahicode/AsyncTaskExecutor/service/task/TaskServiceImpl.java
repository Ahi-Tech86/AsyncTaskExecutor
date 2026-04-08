package com.ahicode.AsyncTaskExecutor.service.task;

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
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskServiceImpl implements TaskService {

    private final Map<TaskType, TaskHandler> handlerMap;
    private final TaskTransactionalService txService;
    private final UserValidationService userValidationService;
    private final Executor taskExecutor;
    private final TaskMapper taskMapper;

    public TaskServiceImpl(
            Executor executor, UserValidationService userValidationService,
            TaskTransactionalService txService, TaskMapper taskMapper, List<TaskHandler> handlers
    ) {
        this.userValidationService = userValidationService;
        this.taskExecutor = executor;
        this.taskMapper = taskMapper;
        this.txService = txService;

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

        TaskEntity savedTask = txService.saveAsPending(task);

        Runnable taskRunnable = handler.createRunnable(task.getTaskUuid(), params);

        try {
            taskExecutor.execute(taskRunnable);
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
                savedTask.getStatus(),
                params
        );
    }
}
