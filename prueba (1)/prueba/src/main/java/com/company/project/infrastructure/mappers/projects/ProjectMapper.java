package com.company.project.infrastructure.mappers.projects;

import com.company.project.domain.model.Project;
import com.company.project.infrastructure.entities.ProjectEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper to convert between Project domain model and ProjectEntity
 */
@Component
public class ProjectMapper {

    public ProjectEntity toEntity(Project project) {
        if (project == null) {
            return null;
        }

        ProjectEntity entity = new ProjectEntity();
        entity.setId(project.getId());
        entity.setOwnerId(project.getOwnerId());
        entity.setName(project.getName());
        entity.setStatus(project.getStatus());
        entity.setDeleted(project.isDeleted());
        return entity;
    }

    public Project toDomain(ProjectEntity entity) {
        if (entity == null) {
            return null;
        }

        Project project = new Project();
        project.setId(entity.getId());
        project.setOwnerId(entity.getOwnerId());
        project.setName(entity.getName());
        project.setStatus(entity.getStatus());
        project.setDeleted(entity.isDeleted());
        return project;
    }
}
