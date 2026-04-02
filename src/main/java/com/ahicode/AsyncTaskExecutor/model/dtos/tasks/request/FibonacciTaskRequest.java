package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FibonacciParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class FibonacciTaskRequest extends TaskRequest<FibonacciParams> {
    private final FibonacciParams params;

    @JsonCreator
    public FibonacciTaskRequest(@JsonProperty("params") FibonacciParams params) {
        this.params = params;
    }

    @Override
    public FibonacciParams getParams() {
        return params;
    }

    @Override
    public TaskType getType() {
        return TaskType.FIBONACCI;
    }
}
