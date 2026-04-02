package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request;

import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FactorialTaskRequest.class, name = "factorial"),
        @JsonSubTypes.Type(value = FibonacciTaskRequest.class, name = "fibonacci"),
        @JsonSubTypes.Type(value = PrimeSieveTaskRequest.class, name = "prime_sieve")
})
public abstract class TaskRequest<P> {
    public abstract P getParams();
    public abstract TaskType getType();
}
