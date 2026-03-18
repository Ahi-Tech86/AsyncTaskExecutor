package com.ahicode.AsyncTaskExecutor.controllers;

import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.TaskDto;
import com.ahicode.AsyncTaskExecutor.model.dtos.tasks.TaskRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @PostMapping
    public ResponseEntity<TaskDto> createTask(@RequestBody TaskRequest taskRequest) {
        return ResponseEntity.ok(null);
    }

    @PostMapping("/batch")
    public ResponseEntity<TaskDto> createBatchTasks(@RequestBody List<TaskRequest> tasksRequest) {
        return ResponseEntity.ok(null);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskDto> getTaskById(@PathVariable Long taskId) {
        return ResponseEntity.ok(null);
    }

    @GetMapping()
    public ResponseEntity<List<TaskDto>> getTasks(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(null);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<TaskDto> cancelTaskById(@PathVariable Long taskId) {
        return ResponseEntity.ok(null);
    }

    @DeleteMapping()
    public ResponseEntity<List<TaskDto>> cancelTasksById(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(null);
    }
}
