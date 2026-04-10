package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.repositories.TaskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskTransactionalService {

    private final TaskRepository repository;

    @Transactional
    public void completeTask(UUID uuid, String resultDescription) {
        TaskEntity task = repository.findByTaskUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + uuid));
        task.setStatus(TaskStatus.COMPLETED);
        task.setCompletedAt(LocalDateTime.now());
        task.setResult(Map.of("result", resultDescription));
        repository.save(task);
    }

    @Transactional
    public void updateToProcessing(UUID uuid) {
        TaskEntity task = repository.findByTaskUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + uuid));
        task.setStartTime(LocalDateTime.now());
        task.setStatus(TaskStatus.PROCESSING);
        repository.save(task);
    }

    @Transactional
    public TaskEntity saveAsPending(TaskEntity task) {
        return repository.save(task);
    }

    @Transactional
    public void saveBatchTasks(List<TaskEntity> tasks) {
        repository.saveAll(tasks);
    }
}
