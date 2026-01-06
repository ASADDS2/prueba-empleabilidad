package com.company.project.domain.ports.in.tasks;

import com.company.project.domain.model.Task;

import java.util.List;
import java.util.UUID;

/**
 * Input port (use case) for listing tasks
 */
public interface ListTasksUseCase {

    /**
     * List all non-deleted tasks for a project
     * 
     * @param projectId The ID of the project
     * @return List of tasks
     * @throws com.company.project.domain.exception.NotFoundException  if project
     *                                                                 not found
     * @throws com.company.project.domain.exception.ForbiddenException if user is
     *                                                                 not the
     *                                                                 project owner
     */
    List<Task> execute(UUID projectId);
}
