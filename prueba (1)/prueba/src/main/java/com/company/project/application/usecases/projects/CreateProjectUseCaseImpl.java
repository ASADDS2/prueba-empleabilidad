package com.company.project.application.usecases.projects;

import com.company.project.domain.model.Project;
import com.company.project.domain.model.ProjectStatus;
import com.company.project.domain.ports.in.projects.CreateProjectUseCase;
import com.company.project.domain.ports.out.CurrentUserPort;
import com.company.project.domain.ports.out.ProjectRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Implementation of CreateProjectUseCase
 * Creates a new project in DRAFT status for the current user
 */
@Service
public class CreateProjectUseCaseImpl implements CreateProjectUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public CreateProjectUseCaseImpl(ProjectRepositoryPort projectRepository,
            CurrentUserPort currentUserPort) {
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public Project execute(String name) {
        UUID currentUserId = currentUserPort.getCurrentUserId();

        Project project = new Project();
        project.setId(UUID.randomUUID());
        project.setOwnerId(currentUserId);
        project.setName(name);
        project.setStatus(ProjectStatus.DRAFT);
        project.setDeleted(false);

        return projectRepository.save(project);
    }
}
