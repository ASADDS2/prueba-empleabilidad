package com.company.project.domain.ports.out;

import com.company.project.domain.model.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Output port for User persistence operations
 * Implemented by infrastructure adapters
 */
public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
