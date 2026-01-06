package com.company.project.infrastructure.repositories;

import com.company.project.infrastructure.entities.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for TaskEntity
 */
@Repository
public interface JpaTaskRepository extends JpaRepository<TaskEntity, UUID> {

    List<TaskEntity> findByProjectIdAndDeletedFalse(UUID projectId);

    @Query("SELECT COUNT(t) FROM TaskEntity t WHERE t.projectId = :projectId AND t.deleted = false")
    long countActiveTasksByProjectId(@Param("projectId") UUID projectId);
}
