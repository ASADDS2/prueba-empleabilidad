package com.company.project.domain.ports.in.projects;

import com.company.project.domain.model.Project;

import java.util.List;

/**
 * Input port (use case) for listing projects
 */
public interface ListProjectsUseCase {

    /**
     * List all non-deleted projects owned by the current user
     * 
     * @return List of projects
     */
    List<Project> execute();
}
