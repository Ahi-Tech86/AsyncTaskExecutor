package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FactorialParams;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class FactorialTaskRequest extends TaskRequest<FactorialParams> {
    private final FactorialParams params;

    @JsonCreator
    public FactorialTaskRequest(@JsonProperty("params") FactorialParams params) {
        this.params = params;
    }

    @Override
    public FactorialParams getParams() {
        return params;
    }

    @Override
    public TaskType getType() {
        return TaskType.FACTORIAL;
    }
}
