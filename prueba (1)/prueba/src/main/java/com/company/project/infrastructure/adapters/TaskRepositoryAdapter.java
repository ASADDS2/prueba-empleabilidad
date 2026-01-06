package com.company.project.infrastructure.adapters;

import com.company.project.domain.model.Task;
import com.company.project.domain.ports.out.TaskRepositoryPort;
import com.company.project.infrastructure.mappers.tasks.TaskMapper;
import com.company.project.infrastructure.repositories.JpaTaskRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Adapter implementing TaskRepositoryPort using JPA
 */
@Component
public class TaskRepositoryAdapter implements TaskRepositoryPort {

    private final JpaTaskRepository jpaRepository;
    private final TaskMapper mapper;

    public TaskRepositoryAdapter(JpaTaskRepository jpaRepository, TaskMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Task save(Task task) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(task)));
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Task> findByProjectIdAndNotDeleted(UUID projectId) {
        return jpaRepository.findByProjectIdAndDeletedFalse(projectId)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long countActiveTasksByProjectId(UUID projectId) {
        return jpaRepository.countActiveTasksByProjectId(projectId);
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.findById(id).ifPresent(task -> {
            task.setDeleted(true);
            jpaRepository.save(task);
        });
    }
}
