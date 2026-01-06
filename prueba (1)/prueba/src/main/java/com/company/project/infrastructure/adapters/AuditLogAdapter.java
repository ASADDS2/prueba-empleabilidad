package com.company.project.infrastructure.adapters;

import com.company.project.domain.ports.out.AuditLogPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Adapter implementing AuditLogPort
 * Logs audit events to console (can be extended to database)
 */
@Component
public class AuditLogAdapter implements AuditLogPort {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogAdapter.class);

    @Override
    public void register(String action, UUID entityId) {
        String logEntry = String.format("[AUDIT] %s - Action: %s, EntityId: %s",
                LocalDateTime.now(), action, entityId);
        logger.info(logEntry);
    }
}
