package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.repositories.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public void updateToInterrupted(UUID uuid) {
        TaskEntity task = repository.findByTaskUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + uuid));
        task.setStatus(TaskStatus.INTERRUPTED);
        repository.save(task);
    }

    @Transactional
    public void updateToFailed(UUID uuid) {
        TaskEntity task = repository.findByTaskUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + uuid));
        task.setStatus(TaskStatus.FAILED);
        repository.save(task);
    }

    @Transactional
    public TaskEntity updateToCancelled(UUID uuid) {
        TaskEntity task = repository.findByTaskUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + uuid));
        task.setStatus(TaskStatus.CANCELLED);
        return repository.save(task);
    }

    @Transactional
    public TaskEntity saveAsPending(TaskEntity task) {
        return repository.save(task);
    }

    @Transactional
    public void saveBatchTasks(List<TaskEntity> tasks) {
        repository.saveAll(tasks);
    }

    @Transactional(readOnly = true)
    public TaskEntity findTaskByUuidAndUserId(UUID taskUuid, Long userId) {
        return repository.findByTaskUuidAndUserId(taskUuid, userId)
                .orElseThrow(() -> new AppException("Task not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public Page<TaskEntity> findTasksByUserId(Long userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<TaskEntity> findTasksByUserIdAndStatus(Long userId, TaskStatus status, Pageable pageable) {
        return repository.findByUserIdAndStatus(userId, status, pageable);
    }
}
