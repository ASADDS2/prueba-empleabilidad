package com.company.project.domain.ports.in.tasks;

import com.company.project.domain.model.Task;

import java.util.UUID;

/**
 * Input port (use case) for completing a task
 * Business Rule: A completed task cannot be modified
 */
public interface CompleteTaskUseCase {

    /**
     * Complete a task
     * 
     * @param taskId The ID of the task to complete
     * @return The completed task
     * @throws com.company.project.domain.exception.NotFoundException     if task
     *                                                                    not found
     * @throws com.company.project.domain.exception.ForbiddenException    if user is
     *                                                                    not the
     *                                                                    project
     *                                                                    owner
     * @throws com.company.project.domain.exception.BusinessRuleException if task is
     *                                                                    already
     *                                                                    completed
     */
    Task execute(UUID taskId);
}
