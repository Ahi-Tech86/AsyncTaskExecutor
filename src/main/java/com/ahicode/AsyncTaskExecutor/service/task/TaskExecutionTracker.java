package com.ahicode.AsyncTaskExecutor.service.task;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

@Component
public class TaskExecutionTracker {

    private final Map<UUID, Future<?>> futureMap = new ConcurrentHashMap<>();

    public void register(UUID taskUuid, Future<?> future) {
        futureMap.put(taskUuid, future);
    }

    public void unregister(UUID taskUuid) {
        futureMap.remove(taskUuid);
    }

    public boolean isCancelled(UUID taskUuid) {
        Future<?> future = futureMap.get(taskUuid);
        return future != null && future.isCancelled();
    }

    public boolean cancel(UUID taskUuid) {
        Future<?> future = futureMap.get(taskUuid);

        if (future != null) {
            return future.cancel(true);
        }

        return false;
    }
}
