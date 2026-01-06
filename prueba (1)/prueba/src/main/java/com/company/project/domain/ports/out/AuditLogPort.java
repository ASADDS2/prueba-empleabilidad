package com.company.project.domain.ports.out;

import java.util.UUID;

/**
 * Output port for audit logging
 * Implemented by infrastructure adapters
 */
public interface AuditLogPort {

    /**
     * Register an audit log entry
     * 
     * @param action   The action performed (e.g., "PROJECT_ACTIVATED",
     *                 "TASK_COMPLETED")
     * @param entityId The ID of the entity affected
     */
    void register(String action, UUID entityId);
}
