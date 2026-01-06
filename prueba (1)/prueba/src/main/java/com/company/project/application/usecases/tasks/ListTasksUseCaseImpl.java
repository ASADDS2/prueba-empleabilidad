package com.company.project.application.usecases.tasks;

import com.company.project.domain.exception.ForbiddenException;
import com.company.project.domain.exception.NotFoundException;
import com.company.project.domain.model.Project;
import com.company.project.domain.model.Task;
import com.company.project.domain.ports.in.tasks.ListTasksUseCase;
import com.company.project.domain.ports.out.CurrentUserPort;
import com.company.project.domain.ports.out.ProjectRepositoryPort;
import com.company.project.domain.ports.out.TaskRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ListTasksUseCase
 * Returns all non-deleted tasks for a project if user is the owner
 */
@Service
public class ListTasksUseCaseImpl implements ListTasksUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public ListTasksUseCaseImpl(TaskRepositoryPort taskRepository,
            ProjectRepositoryPort projectRepository,
            CurrentUserPort currentUserPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public List<Task> execute(UUID projectId) {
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
            throw new ForbiddenException("You are not authorized to view tasks for this project");
        }

        return taskRepository.findByProjectIdAndNotDeleted(projectId);
    }
}
