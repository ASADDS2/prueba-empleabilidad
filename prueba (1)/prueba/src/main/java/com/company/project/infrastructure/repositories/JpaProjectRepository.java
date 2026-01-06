package com.company.project.infrastructure.repositories;

import com.company.project.infrastructure.entities.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for ProjectEntity
 */
@Repository
public interface JpaProjectRepository extends JpaRepository<ProjectEntity, UUID> {

    List<ProjectEntity> findByOwnerIdAndDeletedFalse(UUID ownerId);
}
