package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FactorialParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public class FactorialTaskResponse extends TaskResponse<FactorialParams> {

    @JsonCreator
    public FactorialTaskResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("params") FactorialParams params,
            @JsonProperty("timestamps") Map<String, Object> timestamps,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") Map<String, Object> result
    ) {
        super(id, params, timestamps, status, result);
    }
}
