package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response;

import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FactorialTaskResponse.class, name = "factorial"),
        @JsonSubTypes.Type(value = FibonacciTaskResponse.class, name = "fibonacci"),
        @JsonSubTypes.Type(value = PrimeSieveTaskResponse.class, name = "prime_sieve")
})
@Getter
public abstract class TaskResponse<P> {
    private final UUID id;
    private final P params;
    private final Map<String, Object> timestamps;
    private final TaskStatus status;
    private final Map<String, Object> result;

    @JsonCreator
    public TaskResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("params") P params,
            @JsonProperty("timestamps") Map<String, Object> timestamps,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") Map<String, Object> result
    ) {
        this.id = id;
        this.params = params;
        this.timestamps = timestamps;
        this.status = status;
        this.result = result;
    }
}
