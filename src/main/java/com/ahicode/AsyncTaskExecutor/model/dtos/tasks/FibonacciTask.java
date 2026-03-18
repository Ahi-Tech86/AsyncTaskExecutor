package com.ahicode.AsyncTaskExecutor.model.dtos.tasks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class FibonacciTask extends TaskRequest {
    private final FibonacciParams params;

    @JsonCreator
    public FibonacciTask(@JsonProperty("params") FibonacciParams params) {
        this.params = params;
    }

    @Getter
    public static class FibonacciParams {
        private final long n;

        @JsonCreator
        public FibonacciParams(@JsonProperty("n") long n) {
            this.n = n;
        }
    }
}
