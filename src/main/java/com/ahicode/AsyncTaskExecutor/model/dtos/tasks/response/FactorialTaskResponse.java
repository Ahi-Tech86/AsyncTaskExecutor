package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FactorialParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class FactorialTaskResponse extends TaskResponse<FactorialParams> {

    @JsonCreator
    public FactorialTaskResponse(
            @JsonProperty("id") String id,
            @JsonProperty("create_at") LocalDateTime createAt,
            @JsonProperty("start_time") LocalDateTime startTime,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") String result,
            @JsonProperty("params") FactorialParams params
    ) {
        super(id, params, createAt, startTime, status, result);
    }
}
