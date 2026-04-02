package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.PrimeSieveParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class PrimeSieveTaskRequest extends TaskRequest<PrimeSieveParams> {
    private final PrimeSieveParams params;

    @JsonCreator
    public PrimeSieveTaskRequest(@JsonProperty("params") PrimeSieveParams params) {
        this.params = params;
    }

    @Override
    public PrimeSieveParams getParams() {
        return params;
    }

    @Override
    public TaskType getType() {
        return TaskType.PRIME_SIEVE;
    }
}
