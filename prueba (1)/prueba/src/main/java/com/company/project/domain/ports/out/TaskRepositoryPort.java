package com.company.project.domain.ports.out;

import com.company.project.domain.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port for Task persistence operations
 * Implemented by infrastructure adapters
 */
public interface TaskRepositoryPort {

    Task save(Task task);

    Optional<Task> findById(UUID id);

    List<Task> findByProjectIdAndNotDeleted(UUID projectId);

    long countActiveTasksByProjectId(UUID projectId);

    void delete(UUID id);
}
