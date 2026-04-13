package com.ahicode.AsyncTaskExecutor.service.mapper;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FactorialParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FibonacciParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.PrimeSieveParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.FactorialTaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.FibonacciTaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.PrimeSieveTaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.ahicode.AsyncTaskExecutor.service.task.ParamsConverter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ObjectFactory;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Mapper(componentModel = "spring", uses = {ParamsConverter.class})
public interface TaskMapper {

    @ObjectFactory
    default TaskResponse<?> createTaskResponse(TaskEntity entity) {
        UUID taskUuid = entity.getTaskUuid();
        Object params = entity.getParams();
        Object result = entity.getResult();
        TaskStatus status = entity.getStatus();
        LocalDateTime createAt = entity.getCreateAt();
        LocalDateTime startTime = entity.getStartTime();
        LocalDateTime completedAt = entity.getCompletedAt();

        Map<String, Object> paramsMap = (Map<String, Object>) params;

        if (entity.getType() == TaskType.FACTORIAL) {
            FactorialParams factorialParams = ParamsConverter.toParams(paramsMap, FactorialParams.class);

            return new FactorialTaskResponse(
                    taskUuid, createAt, startTime, completedAt, status, result.toString(), factorialParams
            );
        } else if (entity.getType() == TaskType.FIBONACCI) {
            FibonacciParams fibonacciParams = ParamsConverter.toParams(paramsMap, FibonacciParams.class);

            return new FibonacciTaskResponse(
                    taskUuid, createAt, startTime, completedAt, status, result.toString(), fibonacciParams
            );
        } else {
            PrimeSieveParams primeParams = ParamsConverter.toParams(paramsMap, PrimeSieveParams.class);

            return new PrimeSieveTaskResponse(
                    taskUuid, createAt, startTime, completedAt, status, result.toString(), primeParams
            );
        }
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "result", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "startTime", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "params", source = "request.params")
    @Mapping(target = "taskUuid", expression = "java(java.util.UUID.randomUUID())")
    TaskEntity toEntity(TaskRequest<?> request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "params", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "startTime", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "result", ignore = true)
    TaskResponse<?> toResponse(TaskEntity entity);
}
