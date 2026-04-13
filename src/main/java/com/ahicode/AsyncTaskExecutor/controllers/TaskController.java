package com.ahicode.AsyncTaskExecutor.controllers;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.response.TaskResponse;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.request.TaskRequest;
import com.ahicode.AsyncTaskExecutor.service.task.TaskService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse<?>> createTask(HttpServletRequest request, @RequestBody TaskRequest<?> taskRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        UUID userId = (UUID) authentication.getPrincipal();

        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(userId, taskRequest));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<TaskResponse<?>>> createBatchTasks(@RequestBody List<TaskRequest<?>> tasksRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        UUID userId = (UUID) authentication.getPrincipal();

        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createBatchTasks(userId, tasksRequest));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponse<?>> getTaskById(@PathVariable String taskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        UUID userId = (UUID) authentication.getPrincipal();

        return ResponseEntity.ok(taskService.getTaskById(userId, UUID.fromString(taskId)));
    }

    @GetMapping()
    public ResponseEntity<List<TaskResponse<?>>> getTasks(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(null);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<TaskResponse<?>> cancelTaskById(@PathVariable Long taskId) {
        return ResponseEntity.ok(null);
    }

    @DeleteMapping()
    public ResponseEntity<List<TaskResponse<?>>> cancelTasksById(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(null);
    }
}
