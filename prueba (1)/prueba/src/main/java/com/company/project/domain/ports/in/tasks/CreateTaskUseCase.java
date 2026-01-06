package com.company.project.domain.ports.in.tasks;

import com.company.project.domain.model.Task;

import java.util.UUID;

/**
 * Input port (use case) for creating a new task
 */
public interface CreateTaskUseCase {

    /**
     * Create a new task for a project
     * 
     * @param projectId The ID of the project
     * @param title     The title of the task
     * @return The created task
     * @throws com.company.project.domain.exception.NotFoundException  if project
     *                                                                 not found
     * @throws com.company.project.domain.exception.ForbiddenException if user is
     *                                                                 not the
     *                                                                 project owner
     */
    Task execute(UUID projectId, String title);
}
