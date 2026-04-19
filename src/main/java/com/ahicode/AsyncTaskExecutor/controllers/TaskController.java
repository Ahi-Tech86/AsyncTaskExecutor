package com.ahicode.AsyncTaskExecutor.controllers;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.service.task.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse<?>> createTask(
            @AuthenticationPrincipal UUID userId, @RequestBody TaskRequest<?> taskRequest
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(userId, taskRequest));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<TaskResponse<?>>> createBatchTasks(
            @AuthenticationPrincipal UUID userId , @RequestBody List<TaskRequest<?>> tasksRequest
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createBatchTasks(userId, tasksRequest));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponse<?>> getTaskById(
            @AuthenticationPrincipal UUID userId, @PathVariable String taskId
    ) {
        return ResponseEntity.ok(taskService.getTaskById(userId, UUID.fromString(taskId)));
    }

    @GetMapping()
    public ResponseEntity<Page<TaskResponse<?>>> getTasks(
            @AuthenticationPrincipal UUID userId, @RequestParam(required = false) String status,
            @PageableDefault(size = 15, sort = "createAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(taskService.getTasks(userId, status, pageable));
    }

    @PatchMapping("/{taskId}")
    public ResponseEntity<TaskResponse<?>> cancelTaskById(
            @AuthenticationPrincipal UUID userId, @PathVariable String taskId
    ) {
        return ResponseEntity.ok(taskService.cancelTask(userId, taskId));
    }

    @DeleteMapping()
    public ResponseEntity<List<TaskResponse<?>>> cancelTasksById(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(null);
    }
}
