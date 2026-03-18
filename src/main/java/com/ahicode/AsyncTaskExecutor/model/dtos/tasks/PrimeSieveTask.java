package com.ahicode.AsyncTaskExecutor.model.dtos.tasks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class PrimeSieveTask extends TaskRequest {
    private final PrimeSieveParams params;

    @JsonCreator
    public PrimeSieveTask(@JsonProperty("params") PrimeSieveParams params) {
        this.params = params;
    }

    @Getter
    public static class PrimeSieveParams {
        private final long limit;

        @JsonCreator
        public PrimeSieveParams(@JsonProperty("limit") long limit) {
            this.limit = limit;
        }
    }
}
