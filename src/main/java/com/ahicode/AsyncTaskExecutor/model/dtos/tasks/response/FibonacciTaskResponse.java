package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FibonacciParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public class FibonacciTaskResponse extends TaskResponse<FibonacciParams> {

    @JsonCreator
    public FibonacciTaskResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("params") FibonacciParams params,
            @JsonProperty("timestamps") Map<String, Object> timestamps,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") Map<String, Object> result
    ) {
        super(id, params, timestamps, status, result);
    }
}
