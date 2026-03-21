package com.ahicode.AsyncTaskExecutor.model.dtos.tasks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class PrimeSieveTask extends TaskRequest<PrimeSieveParams> {
    private final PrimeSieveParams params;

    @JsonCreator
    public PrimeSieveTask(@JsonProperty("params") PrimeSieveParams params) {
        this.params = params;
    }

    @Override
    public PrimeSieveParams getParams() {
        return params;
    }
}
