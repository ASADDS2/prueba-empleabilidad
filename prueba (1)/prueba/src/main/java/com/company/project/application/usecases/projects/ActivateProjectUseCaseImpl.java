package com.company.project.application.usecases.projects;

import com.company.project.domain.exception.BusinessRuleException;
import com.company.project.domain.exception.ForbiddenException;
import com.company.project.domain.exception.NotFoundException;
import com.company.project.domain.model.Project;
import com.company.project.domain.model.ProjectStatus;
import com.company.project.domain.ports.in.projects.ActivateProjectUseCase;
import com.company.project.domain.ports.out.AuditLogPort;
import com.company.project.domain.ports.out.CurrentUserPort;
import com.company.project.domain.ports.out.NotificationPort;
import com.company.project.domain.ports.out.ProjectRepositoryPort;
import com.company.project.domain.ports.out.TaskRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Implementation of ActivateProjectUseCase
 * Business Rules:
 * 1. Project must have at least one active (non-deleted) task
 * 2. Only the project owner can activate it
 * 3. Generates audit log and notification
 */
@Service
public class ActivateProjectUseCaseImpl implements ActivateProjectUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final TaskRepositoryPort taskRepository;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;

    public ActivateProjectUseCaseImpl(ProjectRepositoryPort projectRepository,
            TaskRepositoryPort taskRepository,
            CurrentUserPort currentUserPort,
            AuditLogPort auditLogPort,
            NotificationPort notificationPort) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.currentUserPort = currentUserPort;
        this.auditLogPort = auditLogPort;
        this.notificationPort = notificationPort;
    }

    @Override
    public Project execute(UUID projectId) {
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
            throw new ForbiddenException("You are not authorized to activate this project");
        }

        // Check if project has at least one active task
        long activeTaskCount = taskRepository.countActiveTasksByProjectId(projectId);
        if (activeTaskCount == 0) {
            throw new BusinessRuleException("Cannot activate project without at least one active task");
        }

        // Activate project
        project.setStatus(ProjectStatus.ACTIVE);
        Project savedProject = projectRepository.save(project);

        // Generate audit log
        auditLogPort.register("PROJECT_ACTIVATED", projectId);

        // Send notification
        notificationPort.notify("Project '" + project.getName() + "' has been activated");

        return savedProject;
    }
}
