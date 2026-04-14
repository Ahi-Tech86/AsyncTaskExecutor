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
import com.ahicode.AsyncTaskExecutor.service.task.TaskServiceImpl;
import com.ahicode.AsyncTaskExecutor.service.task.TaskTransactionalService;
import com.ahicode.AsyncTaskExecutor.service.validation.UserValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

import static org.assertj.core.api.Assertions.assertThat;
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
    @Mock private ParamsConverter paramsConverter;
    @Mock private TaskTransactionalService txService;
    @Mock private Executor taskExecutor;
    @Mock private TaskMapper taskMapper;

    private TaskServiceImpl service;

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
                List.of(primeSieveTaskHandler, fibonacciTaskHandler, factorialTaskHandler)
        );
    }

    @Nested
    class CreateTaskTests {

        @Test
        void createTask_ShouldReturnTaskResponse() {
            TaskRequest<FactorialParams> request = new FactorialTaskRequest(factorialParams);

            Long userId = 42L;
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

            doNothing().when(taskExecutor).execute(any(Runnable.class));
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
            verify(taskExecutor).execute(runnableMock);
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

            verify(validationService, never()).getUserIdByPublicId(any());
            verify(taskMapper, never()).toEntity(any());
            verify(txService, never()).saveAsPending(any());
            verify(taskExecutor, never()).execute(any());
            verify(txService, never()).updateToProcessing(any());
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
        }

        @Test
        void createTask_ShouldReturnTaskResponse_WhenTaskExecutorQueueIsFull() {
            TaskRequest<FactorialParams> request = new FactorialTaskRequest(factorialParams);

            Long userId = 42L;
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

            doThrow(new RejectedExecutionException()).when(taskExecutor).execute(any(Runnable.class));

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
            verify(taskExecutor).execute(runnableMock);
            verify(factorialTaskHandler).createResponse(
                    eq(taskUuid),
                    any(LocalDateTime.class),
                    any(),
                    any(),
                    eq(TaskStatus.PENDING),
                    eq(factorialParams)
            );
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

            Long userId = 42L;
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

            verify(taskExecutor, times(3)).execute(any(Runnable.class));
            verify(taskExecutor).execute(factorialTaskRunnable);
            verify(taskExecutor).execute(fibonacciTaskRunnable);
            verify(taskExecutor).execute(primeSieveTaskRunnable);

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
            verifyNoInteractions(taskMapper);
            verifyNoInteractions(txService);
            verifyNoInteractions(taskExecutor);
        }

        @Test
        void createBatchTasks_ShouldReturnListOfTaskResponse_WhenTaskExecutorQueueIsFull() {
            List<TaskRequest<?>> requests = List.of(
                    new FactorialTaskRequest(factorialParams),
                    new FibonacciTaskRequest(new FibonacciParams(1500L))
            );

            Long userId = 42L;
            when(validationService.getUserIdByPublicId(userUuid)).thenReturn(userId);

            TaskEntity factorialTaskEntity = new TaskEntity();
            factorialTaskEntity.setType(TaskType.FACTORIAL);
            TaskEntity fibonacciTaskEntity = new TaskEntity();
            fibonacciTaskEntity.setType(TaskType.FIBONACCI);

            List<TaskEntity> entities = List.of(factorialTaskEntity, fibonacciTaskEntity);

            for (TaskEntity entity : entities) {
                entity.setTaskUuid(UUID.randomUUID());
                entity.setUserId(userId);
                entity.setStatus(TaskStatus.PENDING);
                entity.setCreateAt(LocalDateTime.now());
            }

            when(taskMapper.toEntity(any(TaskRequest.class)))
                    .thenReturn(factorialTaskEntity, fibonacciTaskEntity);

            doNothing().when(txService).saveBatchTasks(anyList());

            Runnable factorialTaskRunnable = mock(Runnable.class);
            Runnable fibonacciTaskRunnable = mock(Runnable.class);

            when(factorialTaskHandler.createRunnable(any(UUID.class), any(FactorialParams.class)))
                    .thenReturn(factorialTaskRunnable);
            when(fibonacciTaskHandler.createRunnable(any(UUID.class), any(FibonacciParams.class)))
                    .thenReturn(fibonacciTaskRunnable);

            TaskResponse<?> factorialResponse = mock(TaskResponse.class);
            TaskResponse<?> fibonacciResponse = mock(TaskResponse.class);

            when(factorialTaskHandler.createResponse(any(UUID.class), any(), any(), any(), any(), any()))
                    .thenAnswer(inv -> factorialResponse);
            when(fibonacciTaskHandler.createResponse(any(UUID.class), any(), any(), any(), any(), any()))
                    .thenAnswer(inv -> fibonacciResponse);

            doThrow(new RejectedExecutionException())
                    .when(taskExecutor).execute(eq(factorialTaskRunnable));
            doNothing().when(taskExecutor).execute(eq(fibonacciTaskRunnable));

            List<TaskResponse<?>> result = service.createBatchTasks(userUuid, requests);

            assertThat(result).hasSize(2);
            assertThat(result.get(0)).isSameAs(factorialResponse);
            assertThat(result.get(1)).isSameAs(fibonacciResponse);

            verify(validationService).getUserIdByPublicId(userUuid);
            verify(taskMapper, times(2)).toEntity(any(TaskRequest.class));

            verify(txService, never()).updateToProcessing(factorialTaskEntity.getTaskUuid());
            verify(txService).updateToProcessing(fibonacciTaskEntity.getTaskUuid());

            verify(taskExecutor).execute(factorialTaskRunnable);
            verify(taskExecutor).execute(fibonacciTaskRunnable);

            verify(factorialTaskHandler).createResponse(eq(factorialTaskEntity.getTaskUuid()), any(), any(), any(), any(), any());
            verify(fibonacciTaskHandler).createResponse(eq(fibonacciTaskEntity.getTaskUuid()), any(), any(), any(), any(), any());
        }
    }
}
