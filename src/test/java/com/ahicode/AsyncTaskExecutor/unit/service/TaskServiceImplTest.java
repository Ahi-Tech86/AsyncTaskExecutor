package com.ahicode.AsyncTaskExecutor.unit.service;

import com.ahicode.AsyncTaskExecutor.exception.AppException;
import com.ahicode.AsyncTaskExecutor.exception.TaskExecutionException;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FactorialParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.FibonacciParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.params.PrimeSieveParams;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.FactorialTaskRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.FibonacciTaskRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.PrimeSieveTaskRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.FactorialTaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskType;
import com.ahicode.AsyncTaskExecutor.service.handlers.FactorialTaskHandler;
import com.ahicode.AsyncTaskExecutor.service.handlers.FibonacciTaskHandler;
import com.ahicode.AsyncTaskExecutor.service.handlers.PrimeSieveTaskHandler;
import com.ahicode.AsyncTaskExecutor.service.mapper.TaskMapper;
import com.ahicode.AsyncTaskExecutor.service.task.ParamsConverter;
import com.ahicode.AsyncTaskExecutor.service.task.TaskExecutionTracker;
import com.ahicode.AsyncTaskExecutor.service.task.TaskServiceImpl;
import com.ahicode.AsyncTaskExecutor.service.task.TaskTransactionalService;
import com.ahicode.AsyncTaskExecutor.service.validation.UserValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceImplTest {

    @Mock private PrimeSieveTaskHandler primeSieveTaskHandler;
    @Mock private FactorialTaskHandler factorialTaskHandler;
    @Mock private FibonacciTaskHandler fibonacciTaskHandler;
    @Mock private UserValidationService validationService;
    @Mock private TaskExecutionTracker executionTracker;
    @Mock private ParamsConverter paramsConverter;
    @Mock private TaskTransactionalService txService;
    @Mock private ExecutorService taskExecutor;
    @Mock private TaskMapper taskMapper;

    private TaskServiceImpl service;

    private final Long userId = 777L;
    private final UUID userUuid = UUID.randomUUID();
    private final UUID notExistentUuid = UUID.randomUUID();
    private final FactorialParams factorialParams = new FactorialParams(1500L);

    @BeforeEach
    void setup() {
        when(primeSieveTaskHandler.getTaskType()).thenReturn(TaskType.PRIME_SIEVE);
        when(fibonacciTaskHandler.getTaskType()).thenReturn(TaskType.FIBONACCI);
        when(factorialTaskHandler.getTaskType()).thenReturn(TaskType.FACTORIAL);

        service = new TaskServiceImpl(
                taskExecutor,
                validationService,
                txService,
                taskMapper,
                List.of(primeSieveTaskHandler, fibonacciTaskHandler, factorialTaskHandler),
                executionTracker
        );
    }

    @Nested
    class CreateTaskTests {

        @Test
        void createTask_ShouldReturnTaskResponse() {
            TaskRequest<FactorialParams> request = new FactorialTaskRequest(factorialParams);

            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            TaskEntity taskEntity = new TaskEntity();
            UUID taskUuid = UUID.randomUUID();
            taskEntity.setUserId(userId);
            taskEntity.setType(TaskType.FACTORIAL);
            taskEntity.setParams(paramsConverter.toMap(factorialParams));
            when(taskMapper.toEntity(request)).thenReturn(taskEntity);

            when(txService.saveAsPending(any(TaskEntity.class))).thenAnswer(inv -> {
                TaskEntity entity = inv.getArgument(0);
                entity.setTaskUuid(taskUuid);
                return entity;
            });

            Runnable runnableMock = mock(Runnable.class);
            when(factorialTaskHandler.createRunnable(eq(taskUuid), eq(factorialParams))).thenReturn(runnableMock);

            Future<?> mockFuture = mock(Future.class);
            doReturn(mockFuture).when(taskExecutor).submit(any(Runnable.class));
            doNothing().when(executionTracker).register(taskUuid, mockFuture);
            doNothing().when(txService).updateToProcessing(taskUuid);

            Map<String, Object> timestampsMap = Map.of(
                    "create_at", LocalDateTime.now(),
                    "start_time", LocalDateTime.now(),
                    "completed_at", LocalDateTime.now()
            );

            TaskResponse<FactorialParams> expectedResponse = new FactorialTaskResponse(
                    taskUuid, factorialParams, timestampsMap, TaskStatus.PENDING, null
            );

            when(factorialTaskHandler.createResponse(
                    eq(taskUuid), any(LocalDateTime.class), any(), any(),
                    any(TaskStatus.class), any(Object.class))).thenReturn((TaskResponse) expectedResponse);

            TaskResponse<?> actualResponse = service.createTask(userUuid, request);

            assertNotNull(actualResponse);
            assertEquals(taskUuid, actualResponse.getId());
            assertEquals(TaskStatus.PENDING, actualResponse.getStatus());

            verify(validationService).getUserIdByPublicId(userUuid);
            verify(taskMapper).toEntity(request);
            verify(txService).saveAsPending(taskEntity);
            verify(factorialTaskHandler).createRunnable(taskUuid, factorialParams);
            verify(taskExecutor).submit(any(Runnable.class));
            verify(executionTracker).register(any(UUID.class), any(Future.class));
            verify(txService).updateToProcessing(taskUuid);
            verify(factorialTaskHandler).createResponse(
                    eq(taskUuid),
                    any(LocalDateTime.class),
                    any(),
                    any(),
                    eq(TaskStatus.PENDING),
                    eq(factorialParams)
            );
        }

        @Test
        void createTask_ShouldThrowException_WhenHandlerNotFound() {
            TaskRequest<?> request = mock(TaskRequest.class);
            when(request.getType()).thenReturn(null);

            TaskExecutionException expectedException = assertThrows(
                    TaskExecutionException.class, () -> service.createTask(userUuid, request)
            );

            assertEquals("Task type is not defined", expectedException.getMessage());

            verifyNoInteractions(validationService, taskMapper, txService, taskExecutor, executionTracker);
        }

        @Test
        void createTask_ShouldThrowException_WhenUserDoesNotExistsByUuid() {
            TaskRequest<FactorialParams> request = new FactorialTaskRequest(factorialParams);

            when(validationService.getUserIdByPublicId(notExistentUuid))
                    .thenThrow(new AppException("User not found", HttpStatus.NOT_FOUND));

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.createTask(notExistentUuid, request)
            );

            assertEquals("User not found", expectedException.getMessage());
            assertEquals(HttpStatus.NOT_FOUND, expectedException.getHttpStatus());

            verify(validationService).getUserIdByPublicId(notExistentUuid);
            verifyNoInteractions(taskMapper, taskExecutor, txService, executionTracker);
        }

        @Test
        void createTask_ShouldReturnTaskResponse_WhenTaskExecutorQueueIsFull() {
            TaskRequest<FactorialParams> request = new FactorialTaskRequest(factorialParams);

            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            TaskEntity taskEntity = new TaskEntity();
            UUID taskUuid = UUID.randomUUID();
            taskEntity.setUserId(userId);
            taskEntity.setType(TaskType.FACTORIAL);
            taskEntity.setParams(paramsConverter.toMap(factorialParams));
            when(taskMapper.toEntity(request)).thenReturn(taskEntity);

            when(txService.saveAsPending(any(TaskEntity.class))).thenAnswer(inv -> {
                TaskEntity entity = inv.getArgument(0);
                entity.setTaskUuid(taskUuid);
                return entity;
            });

            Runnable runnableMock = mock(Runnable.class);
            when(factorialTaskHandler.createRunnable(eq(taskUuid), eq(factorialParams))).thenReturn(runnableMock);

            doThrow(new RejectedExecutionException()).when(taskExecutor).submit(any(Runnable.class));

            Map<String, Object> timestampsMap = Map.of(
                    "create_at", LocalDateTime.now(),
                    "start_time", LocalDateTime.now(),
                    "completed_at", LocalDateTime.now()
            );

            TaskResponse<FactorialParams> expectedResponse = new FactorialTaskResponse(
                    taskUuid, factorialParams, timestampsMap, TaskStatus.PENDING, null
            );

            when(factorialTaskHandler.createResponse(
                    eq(taskUuid), any(LocalDateTime.class), any(), any(),
                    any(TaskStatus.class), any(Object.class))).thenReturn((TaskResponse) expectedResponse);

            TaskResponse<?> actualResponse = service.createTask(userUuid, request);

            assertNotNull(actualResponse);
            assertEquals(taskUuid, actualResponse.getId());
            assertEquals(TaskStatus.PENDING, actualResponse.getStatus());

            verify(validationService).getUserIdByPublicId(userUuid);
            verify(taskMapper).toEntity(request);
            verify(txService).saveAsPending(taskEntity);
            verify(factorialTaskHandler).createRunnable(taskUuid, factorialParams);
            verify(taskExecutor).submit(any(Runnable.class));
            verify(factorialTaskHandler).createResponse(
                    eq(taskUuid),
                    any(LocalDateTime.class),
                    any(),
                    any(),
                    eq(TaskStatus.PENDING),
                    eq(factorialParams)
            );
            verifyNoInteractions(executionTracker);
        }
    }

    @Nested
    class CreateBatchTasksTest {

        @Test
        void createBatchTasks_ShouldReturnListOfTaskResponse() {
            List<TaskRequest<?>> requests = List.of(
                    new FactorialTaskRequest(factorialParams),
                    new FibonacciTaskRequest(new FibonacciParams(1500L)),
                    new PrimeSieveTaskRequest(new PrimeSieveParams(1500L))
            );

            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            TaskEntity factorialTaskEntity = new TaskEntity();
            factorialTaskEntity.setType(TaskType.FACTORIAL);
            TaskEntity fibonacciTaskEntity = new TaskEntity();
            fibonacciTaskEntity.setType(TaskType.FIBONACCI);
            TaskEntity primeSieveTaskEntity = new TaskEntity();
            primeSieveTaskEntity.setType(TaskType.PRIME_SIEVE);

            List<TaskEntity> entities = List.of(factorialTaskEntity, fibonacciTaskEntity, primeSieveTaskEntity);

            for (TaskEntity entity : entities) {
                entity.setTaskUuid(UUID.randomUUID());
                entity.setUserId(userId);
                entity.setStatus(TaskStatus.PENDING);
                entity.setCreateAt(LocalDateTime.now());
            }

            when(taskMapper.toEntity(any(TaskRequest.class)))
                    .thenReturn(factorialTaskEntity, fibonacciTaskEntity, primeSieveTaskEntity);

            doNothing().when(txService).saveBatchTasks(anyList());

            Runnable factorialTaskRunnable = mock(Runnable.class);
            Runnable fibonacciTaskRunnable = mock(Runnable.class);
            Runnable primeSieveTaskRunnable = mock(Runnable.class);

            when(factorialTaskHandler.createRunnable(any(UUID.class), any(FactorialParams.class)))
                    .thenReturn(factorialTaskRunnable);
            when(fibonacciTaskHandler.createRunnable(any(UUID.class), any(FibonacciParams.class)))
                    .thenReturn(fibonacciTaskRunnable);
            when(primeSieveTaskHandler.createRunnable(any(UUID.class), any(PrimeSieveParams.class)))
                    .thenReturn(primeSieveTaskRunnable);

            TaskResponse<?> factorialResponse = mock(TaskResponse.class);
            TaskResponse<?> fibonacciResponse = mock(TaskResponse.class);
            TaskResponse<?> primeSieveResponse = mock(TaskResponse.class);

            when(factorialTaskHandler.createResponse(any(UUID.class), any(), any(), any(), any(), any()))
                    .thenAnswer(inv -> factorialResponse);
            when(fibonacciTaskHandler.createResponse(any(UUID.class), any(), any(), any(), any(), any()))
                    .thenAnswer(inv -> fibonacciResponse);
            when(primeSieveTaskHandler.createResponse(any(UUID.class), any(), any(), any(), any(), any()))
                    .thenAnswer(inv -> primeSieveResponse);

            List<TaskResponse<?>> result = service.createBatchTasks(userUuid, requests);

            assertThat(result).hasSize(3);
            assertThat(result.get(0)).isSameAs(factorialResponse);
            assertThat(result.get(1)).isSameAs(fibonacciResponse);
            assertThat(result.get(2)).isSameAs(primeSieveResponse);

            verify(validationService).getUserIdByPublicId(userUuid);
            verify(taskMapper, times(3)).toEntity(any(TaskRequest.class));

            ArgumentCaptor<List<TaskEntity>> captor = ArgumentCaptor.forClass(List.class);
            verify(txService).saveBatchTasks(captor.capture());
            List<TaskEntity> savedEntities = captor.getValue();
            assertThat(savedEntities).hasSize(3);

            for (TaskEntity task : savedEntities) {
                assertThat(task.getUserId()).isEqualTo(userId);
                assertThat(task.getStatus()).isEqualTo(TaskStatus.PENDING);
                assertThat(task.getCreateAt()).isNotNull();
            }

            verify(factorialTaskHandler).createRunnable(any(UUID.class), any(FactorialParams.class));
            verify(fibonacciTaskHandler).createRunnable(any(UUID.class), any(FibonacciParams.class));
            verify(primeSieveTaskHandler).createRunnable(any(UUID.class), any(PrimeSieveParams.class));

            verify(taskExecutor, times(3)).submit(any(Runnable.class));
            verify(executionTracker, times(3)).register(any(UUID.class), any(Future.class));

            verify(txService).updateToProcessing(factorialTaskEntity.getTaskUuid());
            verify(txService).updateToProcessing(fibonacciTaskEntity.getTaskUuid());
            verify(txService).updateToProcessing(primeSieveTaskEntity.getTaskUuid());

            verify(factorialTaskHandler).createResponse(eq(factorialTaskEntity.getTaskUuid()), any(), any(), any(), any(), any());
            verify(fibonacciTaskHandler).createResponse(eq(fibonacciTaskEntity.getTaskUuid()), any(), any(), any(), any(), any());
            verify(primeSieveTaskHandler).createResponse(eq(primeSieveTaskEntity.getTaskUuid()), any(), any(), any(), any(), any());
        }

        @Test
        void createBatchTasks_ShouldThrowException_WhenUserDoesNotExistsByUuid() {
            List<TaskRequest<?>> requests = List.of(
                    new FactorialTaskRequest(factorialParams),
                    new FibonacciTaskRequest(new FibonacciParams(1500L)),
                    new PrimeSieveTaskRequest(new PrimeSieveParams(1500L))
            );

            when(validationService.getUserIdByPublicId(userUuid))
                    .thenThrow(new AppException("User not found", HttpStatus.NOT_FOUND));

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.createBatchTasks(userUuid, requests)
            );

            assertEquals("User not found", expectedException.getMessage());
            assertEquals(HttpStatus.NOT_FOUND, expectedException.getHttpStatus());

            verify(validationService).getUserIdByPublicId(userUuid);
            verifyNoInteractions(taskMapper, taskExecutor, executionTracker, txService);
        }

        @Test
        void createBatchTasks_ShouldThrowException_WhenHandlerNotFound() {
            TaskRequest<?> unknownTaskRequest = mock(TaskRequest.class);
            when(unknownTaskRequest.getType()).thenReturn(null);

            List<TaskRequest<?>> requests = List.of(
                    new FactorialTaskRequest(factorialParams), unknownTaskRequest
            );

            TaskExecutionException expectedException = assertThrows(
                    TaskExecutionException.class, () -> service.createBatchTasks(userUuid, requests)
            );

            assertEquals("Task type is not defined null", expectedException.getMessage());

            verify(validationService).getUserIdByPublicId(userUuid);
            verifyNoInteractions(taskMapper, txService, taskExecutor, executionTracker);
        }

        @Test
        void createBatchTasks_ShouldReturnListOfTaskResponse_WhenTaskExecutorQueueIsFull() {
            List<TaskRequest<?>> requests = List.of(
                    new FactorialTaskRequest(factorialParams)
            );

            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            TaskEntity factorialTaskEntity = new TaskEntity();
            factorialTaskEntity.setType(TaskType.FACTORIAL);

            List<TaskEntity> entities = List.of(factorialTaskEntity);

            for (TaskEntity entity : entities) {
                entity.setTaskUuid(UUID.randomUUID());
                entity.setUserId(userId);
                entity.setStatus(TaskStatus.PENDING);
                entity.setCreateAt(LocalDateTime.now());
            }

            when(taskMapper.toEntity(any(TaskRequest.class)))
                    .thenReturn(factorialTaskEntity);

            doNothing().when(txService).saveBatchTasks(anyList());

            Runnable factorialTaskRunnable = mock(Runnable.class);

            when(factorialTaskHandler.createRunnable(any(UUID.class), any(FactorialParams.class)))
                    .thenReturn(factorialTaskRunnable);

            TaskResponse<?> factorialResponse = mock(TaskResponse.class);

            when(factorialTaskHandler.createResponse(any(UUID.class), any(), any(), any(), any(), any()))
                    .thenAnswer(inv -> factorialResponse);

            doThrow(new RejectedExecutionException())
                    .when(taskExecutor).submit(any(Runnable.class));

            List<TaskResponse<?>> result = service.createBatchTasks(userUuid, requests);

            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isSameAs(factorialResponse);

            verify(validationService).getUserIdByPublicId(userUuid);
            verify(taskMapper, times(1)).toEntity(any(TaskRequest.class));
            verify(factorialTaskHandler).createResponse(eq(factorialTaskEntity.getTaskUuid()), any(), any(), any(), any(), any());
            verify(txService, never()).updateToProcessing(any(UUID.class));
            verifyNoInteractions(executionTracker);
        }
    }

    @Nested
    class GetTaskByIdTest {

        private final UUID taskUuid = UUID.randomUUID();

        @Test
        void getTaskById_ShouldReturnTaskResponse() {
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            TaskEntity task = new TaskEntity();
            task.setUserId(userId);
            task.setTaskUuid(taskUuid);
            when(txService.findTaskByUuidAndUserId(taskUuid, userId)).thenReturn(task);

            TaskResponse<?> response = new FactorialTaskResponse(
                    taskUuid,
                    factorialParams,
                    Map.of(),
                    TaskStatus.FAILED,
                    Map.of()
            );
            doReturn(response).when(taskMapper).toResponse(task);

            TaskResponse<?> expectedResponse = service.getTaskById(userUuid, taskUuid);

            assertThat(expectedResponse).isNotNull();
            assertThat(expectedResponse.getId()).isEqualTo(taskUuid);
            assertThat(expectedResponse.getParams()).isEqualTo(factorialParams);
            assertThat(expectedResponse.getTimestamps()).isEqualTo(Map.of());
            assertThat(expectedResponse.getStatus()).isEqualTo(response.getStatus());
            assertThat(expectedResponse.getResult()).isEqualTo(Map.of());

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verify(txService).findTaskByUuidAndUserId(any(UUID.class), any(Long.class));
            verify(taskMapper).toResponse(any(TaskEntity.class));
        }

        @Test
        void getTaskById_ShouldThrowException_WhenUserDoesNotExistsByUuid() {
            when(validationService.getUserIdByPublicId(userUuid))
                    .thenThrow(new AppException("User not found", HttpStatus.NOT_FOUND));

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.getTaskById(userUuid, taskUuid)
            );

            assertThat(expectedException.getMessage()).isEqualTo("User not found");
            assertThat(expectedException.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
        }

        @Test
        void getTaskById_ShouldThrowException_WhenTaskDoesNotExistsByTaskUuid() {
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            when(txService.findTaskByUuidAndUserId(taskUuid, userId))
                    .thenThrow(new AppException("Task not found", HttpStatus.NOT_FOUND));

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.getTaskById(userUuid, taskUuid)
            );

            assertThat(expectedException.getMessage()).isEqualTo("Task not found");
            assertThat(expectedException.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verify(txService).findTaskByUuidAndUserId(any(UUID.class), any(Long.class));
        }
    }

    @Nested
    class GetTasksTest {

        private final Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());

        @Test
        void getTasks_ShouldReturnPageTasks_WhenStatusIsNull() {
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            TaskEntity task = new TaskEntity();
            task.setTaskUuid(UUID.randomUUID());
            task.setUserId(userId);
            Page<TaskEntity> pageTasks = new PageImpl<>(List.of(task));

            when(txService.findTasksByUserId(userId, pageable)).thenReturn(pageTasks);

            TaskResponse<?> taskResponse = mock(TaskResponse.class);
            doReturn(taskResponse).when(taskMapper).toResponse(task);

            Page<TaskResponse<?>> expected = service.getTasks(userUuid, null, pageable);

            assertThat(expected).isNotNull();
            assertThat(expected.getContent()).hasSize(1);
            assertThat(expected.getContent().get(0)).isSameAs(taskResponse);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verify(txService).findTasksByUserId(any(Long.class), any(Pageable.class));
            verify(txService, never()).findTasksByUserIdAndStatus(any(Long.class), any(TaskStatus.class), any(Pageable.class));
            verify(taskMapper).toResponse(any(TaskEntity.class));
        }

        @Test
        void getTasks_ShouldReturnPageTasksByStatus() {
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            TaskEntity task = new TaskEntity();
            task.setTaskUuid(UUID.randomUUID());
            task.setUserId(userId);
            task.setStatus(TaskStatus.PENDING);
            Page<TaskEntity> pageTasks = new PageImpl<>(List.of(task));

            when(txService.findTasksByUserIdAndStatus(userId, TaskStatus.PENDING, pageable)).thenReturn(pageTasks);

            TaskResponse<?> taskResponse = mock(TaskResponse.class);
            doReturn(taskResponse).when(taskMapper).toResponse(task);

            Page<TaskResponse<?>> expected = service.getTasks(userUuid, "pending", pageable);

            assertThat(expected).isNotNull();
            assertThat(expected.getContent()).hasSize(1);
            assertThat(expected.getContent().get(0)).isSameAs(taskResponse);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verify(txService, never()).findTasksByUserId(any(Long.class), any(Pageable.class));
            verify(txService).findTasksByUserIdAndStatus(any(Long.class), any(TaskStatus.class), any(Pageable.class));
            verify(taskMapper).toResponse(any(TaskEntity.class));
        }

        @Test
        void getTasks_ShouldReturnEmptyPageTasks_WhenTasksDoesNotExistsByUserId() {
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            Page<TaskEntity> tasksPage = Page.empty();
            when(txService.findTasksByUserId(userId, pageable)).thenReturn(tasksPage);

            Page<TaskResponse<?>> expectedResponse = service.getTasks(userUuid, null, pageable);

            assertThat(expectedResponse).isNotNull();
            assertThat(expectedResponse.getContent()).hasSize(0);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verify(txService).findTasksByUserId(any(Long.class), any(Pageable.class));
            verifyNoInteractions(taskMapper);
            verify(txService, never()).findTasksByUserIdAndStatus(any(Long.class), any(TaskStatus.class), any(Pageable.class));
        }

        @Test
        void getTasks_ShouldThrowException_WhenUserDoesNotExistsByUuid() {
            when(validationService.getUserIdByPublicId(userUuid))
                    .thenThrow(new AppException("User not found", HttpStatus.NOT_FOUND));

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.getTasks(userUuid, "pending", pageable)
            );

            assertThat(expectedException.getMessage()).isEqualTo("User not found");
            assertThat(expectedException.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verifyNoInteractions(txService);
            verifyNoInteractions(taskMapper);
        }

        @Test
        void getTasks_ShouldThrowException_WhenStatusIsInvalid() {
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.getTasks(userUuid, "finished", pageable)
            );

            assertThat(expectedException.getMessage()).isEqualTo("Invalid status value");
            assertThat(expectedException.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verifyNoInteractions(txService);
            verifyNoInteractions(taskMapper);
        }
    }

    @Nested
    class CancelTaskTest {

        private final UUID taskUuid = UUID.randomUUID();
        private final String taskStringUuid = taskUuid.toString();

        @Test
        void cancelTask_ShouldReturnCancelledTaskResponse() {
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            when(executionTracker.cancel(taskUuid)).thenReturn(true);

            TaskEntity cancelledTask = new TaskEntity();
            cancelledTask.setTaskUuid(taskUuid);
            cancelledTask.setUserId(userId);
            cancelledTask.setStatus(TaskStatus.PROCESSING);
            when(txService.findTaskByUuidAndUserId(taskUuid, userId)).thenReturn(cancelledTask);

            TaskResponse<?> expectedResponse = new FactorialTaskResponse(
                    taskUuid,
                    factorialParams,
                    Map.of(),
                    TaskStatus.CANCELLED,
                    Map.of()
            );
            doReturn(expectedResponse).when(taskMapper).toResponse(cancelledTask);

            TaskResponse<?> actualResponse = service.cancelTask(userUuid, taskStringUuid);

            assertThat(actualResponse).isSameAs(expectedResponse);
            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verify(executionTracker).cancel(any(UUID.class));
            verify(txService).findTaskByUuidAndUserId(any(UUID.class), any(Long.class));
            verify(taskMapper).toResponse(any(TaskEntity.class));
        }

        @ParameterizedTest
        @ValueSource(strings = {"1", "ea3aa2f0-639c-4904-9750-909569e90c561", "status00-tea2-7777-909569e90c561"})
        void cancelTask_ShouldThrowException_WhenTaskUuidIsInvalid(String invalidUuid) {
            assertThatThrownBy(() -> service.cancelTask(userUuid, invalidUuid))
                    .isInstanceOf(AppException.class)
                    .extracting(ex -> ((AppException) ex).getHttpStatus())
                    .isEqualTo(HttpStatus.BAD_REQUEST);

            verifyNoInteractions(taskMapper, txService, validationService);
        }

        @Test
        void cancelTask_ShouldThrowException_WhenUserDoesNotExistsByUuid() {
            when(validationService.getUserIdByPublicId(userUuid))
                    .thenThrow(new AppException("User not found", HttpStatus.NOT_FOUND));

            assertThatThrownBy(() -> service.cancelTask(userUuid, taskStringUuid))
                    .isInstanceOf(AppException.class)
                    .extracting(ex -> ((AppException) ex).getHttpStatus())
                    .isEqualTo(HttpStatus.NOT_FOUND);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verifyNoInteractions(taskMapper, txService);
        }

        @Test
        void cancelTask_ShouldThrowException_WhenTaskDoesNotExistsByUuid() {
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            when(executionTracker.cancel(taskUuid)).thenReturn(true);

            when(txService.findTaskByUuidAndUserId(taskUuid, userId)).thenThrow(
                    new AppException("Task not found", HttpStatus.NOT_FOUND)
            );

            assertThatThrownBy(() -> service.cancelTask(userUuid, taskStringUuid))
                    .isInstanceOf(AppException.class)
                    .extracting(ex -> ((AppException) ex).getHttpStatus())
                    .isEqualTo(HttpStatus.NOT_FOUND);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verify(executionTracker).cancel(any(UUID.class));
            verify(txService).findTaskByUuidAndUserId(any(UUID.class), any(Long.class));
            verifyNoInteractions(taskMapper);
        }

        @Test
        void cancelTask_ShouldThrowException_WhenTaskCompletedExecutionAndWeCantCancelTask() {
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            when(executionTracker.cancel(taskUuid)).thenReturn(false);

            AppException expectedException = assertThrows(
                    AppException.class, () -> service.cancelTask(userUuid, taskStringUuid)
            );

            assertThat(expectedException.getMessage()).isEqualTo("Task not found or already completed");
            assertThat(expectedException.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);

            verify(validationService).getUserIdByPublicId(any(UUID.class));
            verify(executionTracker).cancel(any(UUID.class));
            verifyNoInteractions(taskMapper);
        }
    }
}
