package com.company.project.application.usecases.projects;

import com.company.project.domain.model.Project;
import com.company.project.domain.ports.in.projects.ListProjectsUseCase;
import com.company.project.domain.ports.out.CurrentUserPort;
import com.company.project.domain.ports.out.ProjectRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ListProjectsUseCase
 * Returns all non-deleted projects owned by the current user
 */
@Service
public class ListProjectsUseCaseImpl implements ListProjectsUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public ListProjectsUseCaseImpl(ProjectRepositoryPort projectRepository,
            CurrentUserPort currentUserPort) {
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public List<Project> execute() {
        UUID currentUserId = currentUserPort.getCurrentUserId();
        return projectRepository.findByOwnerIdAndNotDeleted(currentUserId);
    }
}
