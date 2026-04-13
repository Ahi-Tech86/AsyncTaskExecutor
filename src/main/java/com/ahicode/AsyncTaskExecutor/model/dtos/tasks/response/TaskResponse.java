package com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response;

import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;

import java.time.LocalDateTime;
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
    private final LocalDateTime createAt;
    private final LocalDateTime startTime;
    private final LocalDateTime completedAt;
    private final TaskStatus status;
    private final String result;

    @JsonCreator
    public TaskResponse(
            @JsonProperty("id") UUID id,
            @JsonProperty("params") P params,
            @JsonProperty("create_at") LocalDateTime createAt,
            @JsonProperty("start_time") LocalDateTime startTime,
            @JsonProperty("completed_at") LocalDateTime completedAt,
            @JsonProperty("status") TaskStatus status,
            @JsonProperty("result") String result
    ) {
        this.id = id;
        this.params = params;
        this.createAt = createAt;
        this.startTime = startTime;
        this.completedAt = completedAt;
        this.status = status;
        this.result = result;
    }
}
