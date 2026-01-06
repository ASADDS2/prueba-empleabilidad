package com.company.project.domain.ports.out;

import com.company.project.domain.model.Project;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port for Project persistence operations
 * Implemented by infrastructure adapters
 */
public interface ProjectRepositoryPort {

    Project save(Project project);

    Optional<Project> findById(UUID id);

    List<Project> findByOwnerIdAndNotDeleted(UUID ownerId);

    void delete(UUID id);
}
