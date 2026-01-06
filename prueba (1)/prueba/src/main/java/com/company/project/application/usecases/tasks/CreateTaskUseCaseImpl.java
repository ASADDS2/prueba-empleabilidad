package com.company.project.application.usecases.tasks;

import com.company.project.domain.exception.ForbiddenException;
import com.company.project.domain.exception.NotFoundException;
import com.company.project.domain.model.Project;
import com.company.project.domain.model.Task;
import com.company.project.domain.ports.in.tasks.CreateTaskUseCase;
import com.company.project.domain.ports.out.CurrentUserPort;
import com.company.project.domain.ports.out.ProjectRepositoryPort;
import com.company.project.domain.ports.out.TaskRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Implementation of CreateTaskUseCase
 * Business Rules:
 * 1. Project must exist and not be deleted
 * 2. Only project owner can create tasks
 */
@Service
public class CreateTaskUseCaseImpl implements CreateTaskUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public CreateTaskUseCaseImpl(TaskRepositoryPort taskRepository,
            ProjectRepositoryPort projectRepository,
            CurrentUserPort currentUserPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public Task execute(UUID projectId, String title) {
        // Get current user
        UUID currentUserId = currentUserPort.getCurrentUserId();

        // Find project
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found with id: " + projectId));

        // Check if deleted
        if (project.isDeleted()) {
            throw new NotFoundException("Project not found with id: " + projectId);
        }

        // Check ownership
        if (!project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("You are not authorized to create tasks for this project");
        }

        // Create task
        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setProjectId(projectId);
        task.setTitle(title);
        task.setCompleted(false);
        task.setDeleted(false);

        return taskRepository.save(task);
    }
}
