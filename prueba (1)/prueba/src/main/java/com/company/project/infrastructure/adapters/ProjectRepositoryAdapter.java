package com.company.project.infrastructure.adapters;

import com.company.project.domain.model.Project;
import com.company.project.domain.ports.out.ProjectRepositoryPort;
import com.company.project.infrastructure.mappers.projects.ProjectMapper;
import com.company.project.infrastructure.repositories.JpaProjectRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Adapter implementing ProjectRepositoryPort using JPA
 */
@Component
public class ProjectRepositoryAdapter implements ProjectRepositoryPort {

    private final JpaProjectRepository jpaRepository;
    private final ProjectMapper mapper;

    public ProjectRepositoryAdapter(JpaProjectRepository jpaRepository, ProjectMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Project save(Project project) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(project)));
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Project> findByOwnerIdAndNotDeleted(UUID ownerId) {
        return jpaRepository.findByOwnerIdAndDeletedFalse(ownerId)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.findById(id).ifPresent(project -> {
            project.setDeleted(true);
            jpaRepository.save(project);
        });
    }
}
