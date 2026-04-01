package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FibonacciParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class FibonacciTaskResponse extends TaskResponse<FibonacciParams> {

    @JsonCreator
    public FibonacciTaskResponse(
            @JsonProperty("id") String id,
            @JsonProperty("create_at") LocalDateTime createAt,
            @JsonProperty("start_time") LocalDateTime startTime,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") String result,
            @JsonProperty("params") FibonacciParams params
    ) {
        super(id, params, createAt, startTime, status, result);
    }
}
