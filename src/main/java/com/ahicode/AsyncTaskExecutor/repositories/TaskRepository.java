package com.ahicode.AsyncTaskExecutor.repositories;

import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    Optional<TaskEntity> findByTaskUuid(UUID taskUuid);
    Optional<TaskEntity> findByTaskUuidAndUserId(UUID taskUuid, Long userId);
    Page<TaskEntity> findByUserIdAndStatus(Long userId, TaskStatus status, Pageable pageable);
    Page<TaskEntity> findByUserId(Long userId, Pageable pageable);
}
