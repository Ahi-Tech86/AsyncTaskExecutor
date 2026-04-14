package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.PrimeSieveParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public class PrimeSieveTaskResponse extends TaskResponse<PrimeSieveParams> {

    @JsonCreator
    public PrimeSieveTaskResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("params") PrimeSieveParams params,
            @JsonProperty("timestamps") Map<String, Object> timestamps,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") Map<String, Object> result
    ) {
        super(id, params, timestamps, status, result);
    }
}
