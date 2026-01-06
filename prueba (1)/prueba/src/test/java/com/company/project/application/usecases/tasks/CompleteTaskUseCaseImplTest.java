package com.company.project.application.usecases.tasks;

import com.company.project.domain.exception.BusinessRuleException;
import com.company.project.domain.exception.ForbiddenException;
import com.company.project.domain.exception.NotFoundException;
import com.company.project.domain.model.Project;
import com.company.project.domain.model.ProjectStatus;
import com.company.project.domain.model.Task;
import com.company.project.domain.ports.out.AuditLogPort;
import com.company.project.domain.ports.out.CurrentUserPort;
import com.company.project.domain.ports.out.NotificationPort;
import com.company.project.domain.ports.out.ProjectRepositoryPort;
import com.company.project.domain.ports.out.TaskRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CompleteTaskUseCaseImpl
 * Tests critical business rules for task completion
 */
@ExtendWith(MockitoExtension.class)
class CompleteTaskUseCaseImplTest {

    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private CurrentUserPort currentUserPort;

    @Mock
    private AuditLogPort auditLogPort;

    @Mock
    private NotificationPort notificationPort;

    @InjectMocks
    private CompleteTaskUseCaseImpl completeTaskUseCase;

    private UUID taskId;
    private UUID projectId;
    private UUID ownerId;
    private UUID otherUserId;
    private Task task;
    private Project project;

    @BeforeEach
    void setUp() {
        taskId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        ownerId = UUID.randomUUID();
        otherUserId = UUID.randomUUID();

        task = new Task();
        task.setId(taskId);
        task.setProjectId(projectId);
        task.setTitle("Test Task");
        task.setCompleted(false);
        task.setDeleted(false);

        project = new Project();
        project.setId(projectId);
        project.setOwnerId(ownerId);
        project.setName("Test Project");
        project.setStatus(ProjectStatus.ACTIVE);
        project.setDeleted(false);
    }

    /**
     * Test 4: CompleteTask_AlreadyCompleted_ShouldFail
     * A task that is already completed cannot be modified
     */
    @Test
    void CompleteTask_AlreadyCompleted_ShouldFail() {
        // Given
        task.setCompleted(true);
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        // When & Then
        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> completeTaskUseCase.execute(taskId));

        assertEquals("Task is already completed and cannot be modified", exception.getMessage());
        verify(taskRepository, never()).save(any(Task.class));
        verify(auditLogPort, never()).register(anyString(), any(UUID.class));
        verify(notificationPort, never()).notify(anyString());
    }

    /**
     * Test 5: CompleteTask_ShouldGenerateAuditAndNotification
     * Completing a task should generate both audit log and notification
     */
    @Test
    void CompleteTask_ShouldGenerateAuditAndNotification() {
        // Given
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        // When
        Task result = completeTaskUseCase.execute(taskId);

        // Then
        assertNotNull(result);
        assertTrue(result.isCompleted());
        verify(taskRepository, times(1)).save(any(Task.class));
        verify(auditLogPort, times(1)).register("TASK_COMPLETED", taskId);
        verify(notificationPort, times(1)).notify(anyString());
    }

    @Test
    void CompleteTask_ByNonOwner_ShouldFail() {
        // Given
        when(currentUserPort.getCurrentUserId()).thenReturn(otherUserId);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        // When & Then
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> completeTaskUseCase.execute(taskId));

        assertEquals("You are not authorized to complete tasks in this project", exception.getMessage());
        verify(taskRepository, never()).save(any(Task.class));
        verify(auditLogPort, never()).register(anyString(), any(UUID.class));
        verify(notificationPort, never()).notify(anyString());
    }

    @Test
    void CompleteTask_TaskNotFound_ShouldFail() {
        // Given
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // When & Then
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> completeTaskUseCase.execute(taskId));

        assertTrue(exception.getMessage().contains("Task not found"));
    }

    @Test
    void CompleteTask_DeletedTask_ShouldFail() {
        // Given
        task.setDeleted(true);
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        // When & Then
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> completeTaskUseCase.execute(taskId));

        assertTrue(exception.getMessage().contains("Task not found"));
    }
}
