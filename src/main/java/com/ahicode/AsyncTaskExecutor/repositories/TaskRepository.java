package com.ahicode.AsyncTaskExecutor.repositories;

import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
}
