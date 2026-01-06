package com.company.project.application.usecases.tasks;

import com.company.project.domain.exception.BusinessRuleException;
import com.company.project.domain.exception.ForbiddenException;
import com.company.project.domain.exception.NotFoundException;
import com.company.project.domain.model.Project;
import com.company.project.domain.model.Task;
import com.company.project.domain.ports.in.tasks.CompleteTaskUseCase;
import com.company.project.domain.ports.out.AuditLogPort;
import com.company.project.domain.ports.out.CurrentUserPort;
import com.company.project.domain.ports.out.NotificationPort;
import com.company.project.domain.ports.out.ProjectRepositoryPort;
import com.company.project.domain.ports.out.TaskRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Implementation of CompleteTaskUseCase
 * Business Rules:
 * 1. Task must not be already completed
 * 2. Only project owner can complete tasks
 * 3. Generates audit log and notification
 */
@Service
public class CompleteTaskUseCaseImpl implements CompleteTaskUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;

    public CompleteTaskUseCaseImpl(TaskRepositoryPort taskRepository,
            ProjectRepositoryPort projectRepository,
            CurrentUserPort currentUserPort,
            AuditLogPort auditLogPort,
            NotificationPort notificationPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
        this.auditLogPort = auditLogPort;
        this.notificationPort = notificationPort;
    }

    @Override
    public Task execute(UUID taskId) {
        // Get current user
        UUID currentUserId = currentUserPort.getCurrentUserId();

        // Find task
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found with id: " + taskId));

        // Check if deleted
        if (task.isDeleted()) {
            throw new NotFoundException("Task not found with id: " + taskId);
        }

        // Check if already completed
        if (task.isCompleted()) {
            throw new BusinessRuleException("Task is already completed and cannot be modified");
        }

        // Find project to verify ownership
        Project project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new NotFoundException("Project not found"));

        // Check ownership
        if (!project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("You are not authorized to complete tasks in this project");
        }

        // Complete task
        task.setCompleted(true);
        Task savedTask = taskRepository.save(task);

        // Generate audit log
        auditLogPort.register("TASK_COMPLETED", taskId);

        // Send notification
        notificationPort.notify("Task '" + task.getTitle() + "' has been completed");

        return savedTask;
    }
}
