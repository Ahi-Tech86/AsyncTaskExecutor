package com.ahicode.AsyncTaskExecutor.service.handlers;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FactorialParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.FactorialTaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.ahicode.AsyncTaskExecutor.service.task.TaskRunnableFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FactorialTaskHandler implements TaskHandler {

    private final TaskRunnableFactory factory;

    @Override
    public TaskType getTaskType() {
        return TaskType.FACTORIAL;
    }

    @Override
    public Runnable createRunnable(UUID taskUuid, Object params) {
        if (!(params instanceof FactorialParams)) {
            throw new IllegalArgumentException("Expected FactorialParams");
        }

        FactorialParams p = (FactorialParams) params;

        return factory.createFactorialTaskRunnable(taskUuid, p.n());
    }

    @Override
    public TaskResponse<?> createResponse(
            UUID id, LocalDateTime createAt, LocalDateTime startTime,
            LocalDateTime completedAt, TaskStatus status, Object params
    ) {
        if (!(params instanceof FactorialParams)) {
            throw new IllegalArgumentException("Expected FactorialParams");
        }

        FactorialParams p = (FactorialParams) params;

        Map<String, Object> timestampsMap = new LinkedHashMap<>();
        timestampsMap.put("create_at", createAt);
        timestampsMap.put("start_time", startTime);
        timestampsMap.put("completed_at", completedAt);

        return new FactorialTaskResponse(id, p, timestampsMap, status, null);
    }
}
