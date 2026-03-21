package com.ahicode.AsyncTaskExecutor.model.dtos.tasks;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FactorialTask.class, name = "factorial"),
        @JsonSubTypes.Type(value = FibonacciTask.class, name = "fibonacci"),
        @JsonSubTypes.Type(value = PrimeSieveTask.class, name = "prime_sieve")
})
public abstract class TaskRequest<P> {
    public abstract P getParams();
}
