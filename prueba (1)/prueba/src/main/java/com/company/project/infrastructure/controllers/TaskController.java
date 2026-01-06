package com.company.project.infrastructure.controllers;

import com.company.project.domain.model.Task;
import com.company.project.domain.ports.in.tasks.CompleteTaskUseCase;
import com.company.project.domain.ports.in.tasks.CreateTaskUseCase;
import com.company.project.domain.ports.in.tasks.ListTasksUseCase;
import com.company.project.infrastructure.mappers.tasks.TaskDtoMapper;
import com.company.project.infrastructure.web.dto.tasks.CreateTaskRequest;
import com.company.project.infrastructure.web.dto.tasks.TaskResponse;
import com.company.project.infrastructure.web.response.AppResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST Controller for task endpoints
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Tasks", description = "Task management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class TaskController {

    private final CreateTaskUseCase createTaskUseCase;
    private final CompleteTaskUseCase completeTaskUseCase;
    private final ListTasksUseCase listTasksUseCase;
    private final TaskDtoMapper mapper;

    public TaskController(CreateTaskUseCase createTaskUseCase,
            CompleteTaskUseCase completeTaskUseCase,
            ListTasksUseCase listTasksUseCase,
            TaskDtoMapper mapper) {
        this.createTaskUseCase = createTaskUseCase;
        this.completeTaskUseCase = completeTaskUseCase;
        this.listTasksUseCase = listTasksUseCase;
        this.mapper = mapper;
    }

    @PostMapping("/projects/{projectId}/tasks")
    @Operation(summary = "Create a new task for a project")
    public ResponseEntity<AppResponse<TaskResponse>> createTask(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateTaskRequest request) {

        Task task = createTaskUseCase.execute(projectId, request.getTitle());
        TaskResponse response = mapper.toResponse(task);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AppResponse.success("Task created successfully", response));
    }

    @GetMapping("/projects/{projectId}/tasks")
    @Operation(summary = "List all tasks for a project")
    public ResponseEntity<AppResponse<List<TaskResponse>>> listTasks(@PathVariable UUID projectId) {
        List<Task> tasks = listTasksUseCase.execute(projectId);
        List<TaskResponse> responses = tasks.stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(AppResponse.success("Tasks retrieved successfully", responses));
    }

    @PatchMapping("/tasks/{id}/complete")
    @Operation(summary = "Mark a task as completed")
    public ResponseEntity<AppResponse<TaskResponse>> completeTask(@PathVariable UUID id) {
        Task task = completeTaskUseCase.execute(id);
        TaskResponse response = mapper.toResponse(task);

        return ResponseEntity.ok(AppResponse.success("Task completed successfully", response));
    }
}
