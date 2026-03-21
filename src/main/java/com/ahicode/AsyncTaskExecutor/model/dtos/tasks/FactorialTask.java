package com.ahicode.AsyncTaskExecutor.model.dtos.tasks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class FactorialTask extends TaskRequest<FactorialParams> {
    private final FactorialParams params;

    @JsonCreator
    public FactorialTask(@JsonProperty("params") FactorialParams params) {
        this.params = params;
    }

    @Override
    public FactorialParams getParams() {
        return params;
    }
}
