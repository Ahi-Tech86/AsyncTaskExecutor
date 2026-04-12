package com.ahicode.AsyncTaskExecutor.slice.repository;

import com.ahicode.AsyncTaskExecutor.config.TestCacheConfiguration;
import com.ahicode.AsyncTaskExecutor.config.TestContainerConfiguration;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.ahicode.AsyncTaskExecutor.repositories.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({TestContainerConfiguration.class, TestCacheConfiguration.class})
public class TaskRepositoryTest {

    private TaskEntity task;

    @Autowired
    private TaskRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setup() {
        UserEntity user = new UserEntity(
                null,
                "test@mail.com",
                "nick",
                "password",
                LocalDateTime.now(),
                UUID.randomUUID()
        );
        entityManager.persistAndFlush(user);

        UUID taskUuid = UUID.randomUUID();
        TaskType taskType = TaskType.FACTORIAL;
        Map<String, Object> taskParams = new HashMap<>();
        TaskStatus taskStatus = TaskStatus.PENDING;
        LocalDateTime createAt = LocalDateTime.now();

        task = new TaskEntity(
                null,
                taskUuid,
                user.getId(),
                taskType,
                taskParams,
                taskStatus,
                createAt,
                null,
                null,
                null
        );
    }

    @Test
    void findByTaskUuid_ShouldReturnTask_WhenTaskUuidExists() {
        TaskEntity savedTask = entityManager.persistAndFlush(task);
        entityManager.clear();

        Optional<TaskEntity> found = repository.findByTaskUuid(savedTask.getTaskUuid());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(savedTask.getId());
        assertThat(found.get().getTaskUuid()).isEqualTo(savedTask.getTaskUuid());
        assertThat(found.get().getUserId()).isEqualTo(savedTask.getUserId());
        assertThat(found.get().getType()).isEqualTo(savedTask.getType());
        assertThat(found.get().getStatus()).isEqualTo(savedTask.getStatus());
        assertThat(found.get().getParams()).isEqualTo(savedTask.getParams());
    }

    @Test
    void findByTaskUuid_ShouldReturnEmpty_WhenTaskUuidDoesNotExists() {
        Optional<TaskEntity> found = repository.findByTaskUuid(UUID.randomUUID());

        assertThat(found).isEmpty();
    }
}
