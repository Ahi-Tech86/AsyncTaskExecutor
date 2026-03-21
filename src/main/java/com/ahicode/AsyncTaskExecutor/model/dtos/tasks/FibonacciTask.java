package com.ahicode.AsyncTaskExecutor.model.dtos.tasks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class FibonacciTask extends TaskRequest<FibonacciParams> {
    private final FibonacciParams params;

    @JsonCreator
    public FibonacciTask(@JsonProperty("params") FibonacciParams params) {
        this.params = params;
    }

    @Override
    public FibonacciParams getParams() {
        return params;
    }
}
