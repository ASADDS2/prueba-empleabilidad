package com.company.project.infrastructure.controllers;

import com.company.project.domain.model.Project;
import com.company.project.domain.ports.in.projects.ActivateProjectUseCase;
import com.company.project.domain.ports.in.projects.CreateProjectUseCase;
import com.company.project.domain.ports.in.projects.ListProjectsUseCase;
import com.company.project.infrastructure.mappers.projects.ProjectDtoMapper;
import com.company.project.infrastructure.web.dto.projects.CreateProjectRequest;
import com.company.project.infrastructure.web.dto.projects.ProjectResponse;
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
 * REST Controller for project endpoints
 */
@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects", description = "Project management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;
    private final ActivateProjectUseCase activateProjectUseCase;
    private final ListProjectsUseCase listProjectsUseCase;
    private final ProjectDtoMapper mapper;

    public ProjectController(CreateProjectUseCase createProjectUseCase,
            ActivateProjectUseCase activateProjectUseCase,
            ListProjectsUseCase listProjectsUseCase,
            ProjectDtoMapper mapper) {
        this.createProjectUseCase = createProjectUseCase;
        this.activateProjectUseCase = activateProjectUseCase;
        this.listProjectsUseCase = listProjectsUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Create a new project")
    public ResponseEntity<AppResponse<ProjectResponse>> createProject(
            @Valid @RequestBody CreateProjectRequest request) {

        Project project = createProjectUseCase.execute(request.getName());
        ProjectResponse response = mapper.toResponse(project);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AppResponse.success("Project created successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all projects for the current user")
    public ResponseEntity<AppResponse<List<ProjectResponse>>> listProjects() {
        List<Project> projects = listProjectsUseCase.execute();
        List<ProjectResponse> responses = projects.stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(AppResponse.success("Projects retrieved successfully", responses));
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activate a project")
    public ResponseEntity<AppResponse<ProjectResponse>> activateProject(@PathVariable UUID id) {
        Project project = activateProjectUseCase.execute(id);
        ProjectResponse response = mapper.toResponse(project);

        return ResponseEntity.ok(AppResponse.success("Project activated successfully", response));
    }
}
