package com.company.project.infrastructure.mappers.tasks;

import com.company.project.domain.model.Task;
import com.company.project.infrastructure.entities.TaskEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper to convert between Task domain model and TaskEntity
 */
@Component
public class TaskMapper {

    public TaskEntity toEntity(Task task) {
        if (task == null) {
            return null;
        }

        TaskEntity entity = new TaskEntity();
        entity.setId(task.getId());
        entity.setProjectId(task.getProjectId());
        entity.setTitle(task.getTitle());
        entity.setCompleted(task.isCompleted());
        entity.setDeleted(task.isDeleted());
        return entity;
    }

    public Task toDomain(TaskEntity entity) {
        if (entity == null) {
            return null;
        }

        Task task = new Task();
        task.setId(entity.getId());
        task.setProjectId(entity.getProjectId());
        task.setTitle(entity.getTitle());
        task.setCompleted(entity.isCompleted());
        task.setDeleted(entity.isDeleted());
        return task;
    }
}
