package com.company.project.domain.ports.in.projects;

import com.company.project.domain.model.Project;

/**
 * Input port (use case) for creating a new project
 */
public interface CreateProjectUseCase {

    /**
     * Create a new project
     * 
     * @param name The name of the project
     * @return The created project
     */
    Project execute(String name);
}
