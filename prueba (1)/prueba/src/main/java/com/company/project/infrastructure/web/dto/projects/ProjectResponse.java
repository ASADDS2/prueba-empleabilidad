package com.company.project.infrastructure.web.dto.projects;

import com.company.project.domain.model.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for project response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {

    private UUID id;
    private UUID ownerId;
    private String name;
    private ProjectStatus status;
}
