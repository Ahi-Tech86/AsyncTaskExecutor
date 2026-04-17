package com.ahicode.AsyncTaskExecutor.slice.repository;

import com.ahicode.AsyncTaskExecutor.config.TestCacheConfiguration;
import com.ahicode.AsyncTaskExecutor.config.TestContainerConfiguration;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.entities.UserEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.ahicode.AsyncTaskExecutor.repositories.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
                "first-test@mail.com",
                "nick1",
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

    @Nested
    class findByTaskUuidTest {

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

    @Nested
    class findByTaskUuidAndUserIdTest {

        @Test
        void findByTaskUuidAndUserId_ShouldReturnTask_WhenTaskExistsByUserIdAndTaskUuid() {
            TaskEntity savedTask = entityManager.persistAndFlush(task);
            entityManager.clear();

            Optional<TaskEntity> found = repository.findByTaskUuidAndUserId(savedTask.getTaskUuid(), savedTask.getUserId());

            assertThat(found.isPresent());
            assertThat(found.get().getId()).isEqualTo(savedTask.getId());
            assertThat(found.get().getTaskUuid()).isEqualTo(savedTask.getTaskUuid());
            assertThat(found.get().getUserId()).isEqualTo(savedTask.getUserId());
            assertThat(found.get().getType()).isEqualTo(savedTask.getType());
            assertThat(found.get().getStatus()).isEqualTo(savedTask.getStatus());
        }

        @Test
        void findByTaskUuidAndUserId_ShouldEmpty_WhenTaskDoesNotExistsByUserId() {
            TaskEntity saved = entityManager.persistAndFlush(task);
            entityManager.clear();

            Optional<TaskEntity> found = repository.findByTaskUuidAndUserId(saved.getTaskUuid(), 9999L);

            assertThat(found.isEmpty());
        }

        @Test
        void findByTaskUuidAndUserId_ShouldEmpty_WhenTaskDoesNotExistsByTaskUuid() {
            TaskEntity savedTask = entityManager.persistAndFlush(task);
            entityManager.clear();

            Optional<TaskEntity> found = repository.findByTaskUuidAndUserId(UUID.randomUUID(), savedTask.getUserId());

            assertThat(found.isEmpty());
        }
    }

    @Nested
    class findByUserIdTest {

        @Test
        void findByUserId_ShouldReturnPageTasks_WhenTasksExistsByUserId() {
            TaskEntity savedTask = entityManager.persistAndFlush(task);
            entityManager.clear();

            Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());

            Page<TaskEntity> resultPage = repository.findByUserId(savedTask.getUserId(), pageable);

            assertThat(resultPage).isNotNull();
            assertThat(resultPage.getContent()).hasSize(1);
            assertThat(resultPage.getTotalElements()).isEqualTo(1);
            assertThat(resultPage.getTotalPages()).isEqualTo(1);
            assertThat(resultPage.getNumber()).isEqualTo(0);
            assertThat(resultPage.getSize()).isEqualTo(10);

            TaskEntity found = resultPage.getContent().get(0);
            assertThat(found.getId()).isEqualTo(savedTask.getId());
            assertThat(found.getTaskUuid()).isEqualTo(savedTask.getTaskUuid());
            assertThat(found.getUserId()).isEqualTo(savedTask.getUserId());
            assertThat(found.getType()).isEqualTo(savedTask.getType());
            assertThat(found.getStatus()).isEqualTo(savedTask.getStatus());
        }

        @Test
        void findByUserId_ShouldReturnEmptyPage_WhenTasksDoesNotExistsByUserId() {
            Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());

            Page<TaskEntity> resultPage = repository.findByUserId(9999L, pageable);

            assertThat(resultPage).isNotNull();
            assertThat(resultPage.getContent()).hasSize(0);
            assertThat(resultPage.getTotalElements()).isEqualTo(0);
            assertThat(resultPage.getTotalPages()).isEqualTo(0);
            assertThat(resultPage.getNumber()).isEqualTo(0);
            assertThat(resultPage.getSize()).isEqualTo(10);
        }
    }

    @Nested
    class findByUserIdAndStatusTest {

        @Test
        void findByUserIdAndStatus_ShouldReturnPageTasks_WhenTasksExistsByUserIdAndStatus() {
            TaskEntity savedTask = entityManager.persistAndFlush(task);
            entityManager.clear();

            Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());

            Page<TaskEntity> resultPage = repository.findByUserIdAndStatus(
                    savedTask.getUserId(),
                    savedTask.getStatus(),
                    pageable
            );

            assertThat(resultPage).isNotNull();
            assertThat(resultPage.getContent()).hasSize(1);
            assertThat(resultPage.getTotalElements()).isEqualTo(1);
            assertThat(resultPage.getTotalPages()).isEqualTo(1);
            assertThat(resultPage.getNumber()).isEqualTo(0);
            assertThat(resultPage.getSize()).isEqualTo(10);

            TaskEntity found = resultPage.getContent().get(0);
            assertThat(found.getId()).isEqualTo(savedTask.getId());
            assertThat(found.getTaskUuid()).isEqualTo(savedTask.getTaskUuid());
            assertThat(found.getUserId()).isEqualTo(savedTask.getUserId());
            assertThat(found.getType()).isEqualTo(savedTask.getType());
            assertThat(found.getStatus()).isEqualTo(savedTask.getStatus());
        }

        @Test
        void findByUserIdAndStatus_ShouldReturnEmptyPage_WhenTasksDoesNotExistsByUserId() {
            Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());

            Page<TaskEntity> resultPage = repository.findByUserIdAndStatus(9999L, task.getStatus(), pageable);

            assertThat(resultPage).isNotNull();
            assertThat(resultPage.getContent()).hasSize(0);
            assertThat(resultPage.getTotalElements()).isEqualTo(0);
            assertThat(resultPage.getTotalPages()).isEqualTo(0);
            assertThat(resultPage.getNumber()).isEqualTo(0);
            assertThat(resultPage.getSize()).isEqualTo(10);
        }

        @Test
        void findByUserIdAndStatus_ShouldReturnEmptyPage_WhenTasksDoesNotExistsByStatus() {
            Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());

            Page<TaskEntity> resultPage = repository.findByUserIdAndStatus(
                    task.getUserId(),
                    TaskStatus.INTERRUPTED,
                    pageable
            );

            assertThat(resultPage).isNotNull();
            assertThat(resultPage.getContent()).hasSize(0);
            assertThat(resultPage.getTotalElements()).isEqualTo(0);
            assertThat(resultPage.getTotalPages()).isEqualTo(0);
            assertThat(resultPage.getNumber()).isEqualTo(0);
            assertThat(resultPage.getSize()).isEqualTo(10);
        }
    }
}
