package com.ahicode.AsyncTaskExecutor.model.dtos.tasks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class FactorialTask extends TaskRequest {
    private final FactorialParams params;

    @JsonCreator
    public FactorialTask(@JsonProperty("params") FactorialParams params) {
        this.params = params;
    }

    public long getN() {
        return params.getN();
    }

    @Getter
    public static class FactorialParams {
        private final long n;

        @JsonCreator
        public FactorialParams(@JsonProperty("n") long n) {
            this.n = n;
        }
    }
}
