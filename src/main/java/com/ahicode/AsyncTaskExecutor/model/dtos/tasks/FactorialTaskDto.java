package com.ahicode.AsyncTaskExecutor.model.dtos.tasks;

import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class FactorialTaskDto extends TaskDto<FactorialParams> {

    @JsonCreator
    public FactorialTaskDto(
            @JsonProperty("id") String id,
            @JsonProperty("create_at") LocalDateTime createAt,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") String result,
            @JsonProperty("params") FactorialParams params
    ) {
        super(id, params, createAt, status, result);
    }
}
