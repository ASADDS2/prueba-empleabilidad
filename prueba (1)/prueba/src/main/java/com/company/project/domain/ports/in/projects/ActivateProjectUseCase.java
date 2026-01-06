package com.company.project.domain.ports.in.projects;

import com.company.project.domain.model.Project;

import java.util.UUID;

/**
 * Input port (use case) for activating a project
 * Business Rule: A project can only be activated if it has at least one active
 * task
 */
public interface ActivateProjectUseCase {

    /**
     * Activate a project
     * 
     * @param projectId The ID of the project to activate
     * @return The activated project
     * @throws com.company.project.domain.exception.NotFoundException     if project
     *                                                                    not found
     * @throws com.company.project.domain.exception.ForbiddenException    if user is
     *                                                                    not the
     *                                                                    owner
     * @throws com.company.project.domain.exception.BusinessRuleException if project
     *                                                                    has no
     *                                                                    active
     *                                                                    tasks
     */
    Project execute(UUID projectId);
}
