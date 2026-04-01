package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.exception.TaskExecutionException;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FactorialParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FibonacciParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.PrimeSieveParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.FactorialTaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.FibonacciTaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.PrimeSieveTaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.repositories.TaskRepository;
import com.ahicode.AsyncTaskExecutor.service.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRunnableFactory taskRunnableFactory;
    private final TaskTypeResolver typeResolver;
    private final TaskRepository taskRepository;
    private final Executor taskExecutor;
    private final TaskMapper taskMapper;

    @Override
    public TaskResponse<?> createTask(Long userId, TaskRequest<?> requestBody) {
        String taskType = typeResolver.resolveType(requestBody);

        TaskEntity task = taskMapper.toEntity(requestBody);
        task.setUserId(userId);
        task.setType(taskType);
        task.setCreateAt(LocalDateTime.now());

        Runnable taskRunnable;

        switch (taskType) {
            case "factorial" -> {
                FactorialParams params = (FactorialParams) requestBody.getParams();
                taskRunnable = taskRunnableFactory.createFactorialTaskRunnable(params.n());
            }
            case "fibonacci" -> {
                FibonacciParams params = (FibonacciParams) requestBody.getParams();
                taskRunnable = taskRunnableFactory.createFibonacciTaskRunnable(params.n());
            }
            case "prime_sieve" -> {
                PrimeSieveParams params = (PrimeSieveParams) requestBody.getParams();
                taskRunnable = taskRunnableFactory.createPrimeSieveTaskRunnable(params.limit());
            }
            default -> throw new TaskExecutionException("Task type is not defined", Thread.currentThread().getName());
        }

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
            task.setStatus(TaskStatus.PENDING);
            savedTask = taskRepository.save(task);
        }

        TaskResponse<?> response;

        switch (taskType) {
            case "factorial" -> {
                response = new FactorialTaskResponse(
                        String.valueOf(savedTask.getId()),
                        savedTask.getCreateAt(),
                        savedTask.getStartTime(),
                        savedTask.getStatus(),
                        null,
                        (FactorialParams) requestBody.getParams()
                );
            }
            case "fibonacci" -> {
                response = new FibonacciTaskResponse(
                        String.valueOf(savedTask.getId()),
                        savedTask.getCreateAt(),
                        savedTask.getStartTime(),
                        savedTask.getStatus(),
                        null,
                        (FibonacciParams) requestBody.getParams()
                );
            }
            case "prime_sieve" -> {
                response = new PrimeSieveTaskResponse(
                        String.valueOf(savedTask.getId()),
                        savedTask.getCreateAt(),
                        savedTask.getStartTime(),
                        savedTask.getStatus(),
                        null,
                        (PrimeSieveParams) requestBody.getParams()
                );
            }
            default -> throw new AppException("", HttpStatus.BAD_REQUEST);
        }

        return response;
    }
}
