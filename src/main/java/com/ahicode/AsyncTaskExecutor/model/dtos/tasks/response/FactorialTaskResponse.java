package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FactorialParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.UUID;

public class FactorialTaskResponse extends TaskResponse<FactorialParams> {

    @JsonCreator
    public FactorialTaskResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("create_at") LocalDateTime createAt,
            @JsonProperty("start_time") LocalDateTime startTime,
            @JsonProperty("completed_at") LocalDateTime completedAt,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") String result,
            @JsonProperty("params") FactorialParams params
    ) {
        super(id, params, createAt, startTime, completedAt, status, result);
    }
}
