package com.company.project.application.usecases.projects;

import com.company.project.domain.exception.BusinessRuleException;
import com.company.project.domain.exception.ForbiddenException;
import com.company.project.domain.exception.NotFoundException;
import com.company.project.domain.model.Project;
import com.company.project.domain.model.ProjectStatus;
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
 * Unit tests for ActivateProjectUseCaseImpl
 * Tests critical business rules for project activation
 */
@ExtendWith(MockitoExtension.class)
class ActivateProjectUseCaseImplTest {

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private CurrentUserPort currentUserPort;

    @Mock
    private AuditLogPort auditLogPort;

    @Mock
    private NotificationPort notificationPort;

    @InjectMocks
    private ActivateProjectUseCaseImpl activateProjectUseCase;

    private UUID projectId;
    private UUID ownerId;
    private UUID otherUserId;
    private Project project;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        ownerId = UUID.randomUUID();
        otherUserId = UUID.randomUUID();

        project = new Project();
        project.setId(projectId);
        project.setOwnerId(ownerId);
        project.setName("Test Project");
        project.setStatus(ProjectStatus.DRAFT);
        project.setDeleted(false);
    }

    /**
     * Test 1: ActivateProject_WithTasks_ShouldSucceed
     * A project with at least one active task should be activated successfully
     */
    @Test
    void ActivateProject_WithTasks_ShouldSucceed() {
        // Given
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(taskRepository.countActiveTasksByProjectId(projectId)).thenReturn(2L);
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        // When
        Project result = activateProjectUseCase.execute(projectId);

        // Then
        assertNotNull(result);
        assertEquals(ProjectStatus.ACTIVE, result.getStatus());
        verify(projectRepository, times(1)).save(any(Project.class));
        verify(auditLogPort, times(1)).register("PROJECT_ACTIVATED", projectId);
        verify(notificationPort, times(1)).notify(anyString());
    }

    /**
     * Test 2: ActivateProject_WithoutTasks_ShouldFail
     * A project without any active tasks should fail activation
     */
    @Test
    void ActivateProject_WithoutTasks_ShouldFail() {
        // Given
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(taskRepository.countActiveTasksByProjectId(projectId)).thenReturn(0L);

        // When & Then
        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> activateProjectUseCase.execute(projectId));

        assertEquals("Cannot activate project without at least one active task", exception.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
        verify(auditLogPort, never()).register(anyString(), any(UUID.class));
        verify(notificationPort, never()).notify(anyString());
    }

    /**
     * Test 3: ActivateProject_ByNonOwner_ShouldFail
     * Only the project owner should be able to activate the project
     */
    @Test
    void ActivateProject_ByNonOwner_ShouldFail() {
        // Given
        when(currentUserPort.getCurrentUserId()).thenReturn(otherUserId);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        // When & Then
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> activateProjectUseCase.execute(projectId));

        assertEquals("You are not authorized to activate this project", exception.getMessage());
        verify(taskRepository, never()).countActiveTasksByProjectId(any(UUID.class));
        verify(projectRepository, never()).save(any(Project.class));
        verify(auditLogPort, never()).register(anyString(), any(UUID.class));
        verify(notificationPort, never()).notify(anyString());
    }

    @Test
    void ActivateProject_ProjectNotFound_ShouldFail() {
        // Given
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        // When & Then
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> activateProjectUseCase.execute(projectId));

        assertTrue(exception.getMessage().contains("Project not found"));
    }

    @Test
    void ActivateProject_DeletedProject_ShouldFail() {
        // Given
        project.setDeleted(true);
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        // When & Then
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> activateProjectUseCase.execute(projectId));

        assertTrue(exception.getMessage().contains("Project not found"));
    }
}
