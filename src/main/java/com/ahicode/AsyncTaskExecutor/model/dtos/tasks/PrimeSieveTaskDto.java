package com.ahicode.AsyncTaskExecutor.model.dtos.tasks;

import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class PrimeSieveTaskDto extends TaskDto<PrimeSieveParams> {

    @JsonCreator
    public PrimeSieveTaskDto(
            @JsonProperty("id") String id,
            @JsonProperty("create_at") LocalDateTime createAt,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") String result,
            @JsonProperty("params") PrimeSieveParams params
    ) {
        super(id, params, createAt, status, result);
    }
}
