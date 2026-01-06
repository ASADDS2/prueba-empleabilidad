package com.company.project.infrastructure.mappers.projects;

import com.company.project.domain.model.Project;
import com.company.project.infrastructure.web.dto.projects.ProjectResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper to convert Project domain model to ProjectResponse DTO
 */
@Component
public class ProjectDtoMapper {

    public ProjectResponse toResponse(Project project) {
        if (project == null) {
            return null;
        }

        return new ProjectResponse(
                project.getId(),
                project.getOwnerId(),
                project.getName(),
                project.getStatus());
    }
}
