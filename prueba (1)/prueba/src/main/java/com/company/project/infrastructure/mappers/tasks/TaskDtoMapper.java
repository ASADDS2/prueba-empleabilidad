package com.company.project.infrastructure.mappers.tasks;

import com.company.project.domain.model.Task;
import com.company.project.infrastructure.web.dto.tasks.TaskResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper to convert Task domain model to TaskResponse DTO
 */
@Component
public class TaskDtoMapper {

    public TaskResponse toResponse(Task task) {
        if (task == null) {
            return null;
        }

        return new TaskResponse(
                task.getId(),
                task.getProjectId(),
                task.getTitle(),
                task.isCompleted());
    }
}
