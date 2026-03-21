package com.ahicode.AsyncTaskExecutor.controllers;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.TaskDto;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.TaskRequest;
import com.ahicode.AsyncTaskExecutor.service.CookieService;
import com.ahicode.AsyncTaskExecutor.service.JwtService;
import com.ahicode.AsyncTaskExecutor.service.TaskService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tasks")
public class TaskController {

    private final CookieService cookieService;
    private final TaskService taskService;
    private final JwtService jwtService;

    @PostMapping
    public ResponseEntity<TaskDto<?>> createTask(HttpServletRequest request, @RequestBody TaskRequest<?> taskRequest) {
        Long userId = jwtService.extractUserIdFromAccessToken(
                cookieService.extractTokenFromCookie(request, "accessToken")
        );
        return ResponseEntity.ok(taskService.createTask(userId, taskRequest));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<TaskDto<?>>> createBatchTasks(@RequestBody List<TaskRequest<?>> tasksRequest) {
        return ResponseEntity.ok(null);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskDto<?>> getTaskById(@PathVariable Long taskId) {
        return ResponseEntity.ok(null);
    }

    @GetMapping()
    public ResponseEntity<List<TaskDto<?>>> getTasks(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(null);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<TaskDto<?>> cancelTaskById(@PathVariable Long taskId) {
        return ResponseEntity.ok(null);
    }

    @DeleteMapping()
    public ResponseEntity<List<TaskDto<?>>> cancelTasksById(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(null);
    }
}
