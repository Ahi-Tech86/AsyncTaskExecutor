package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.PrimeSieveParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.UUID;

public class PrimeSieveTaskResponse extends TaskResponse<PrimeSieveParams> {

    @JsonCreator
    public PrimeSieveTaskResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("create_at") LocalDateTime createAt,
            @JsonProperty("startTime") LocalDateTime startTime,
            @JsonProperty("completed_at") LocalDateTime completedAt,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") String result,
            @JsonProperty("params") PrimeSieveParams params
    ) {
        super(id, params, createAt, startTime, completedAt, status, result);
    }
}
