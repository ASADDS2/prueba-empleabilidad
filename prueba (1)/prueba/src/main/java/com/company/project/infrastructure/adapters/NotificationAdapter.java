package com.company.project.infrastructure.adapters;

import com.company.project.domain.ports.out.NotificationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Adapter implementing NotificationPort
 * Sends notifications to console (can be extended to email/SMS)
 */
@Component
public class NotificationAdapter implements NotificationPort {

    private static final Logger logger = LoggerFactory.getLogger(NotificationAdapter.class);

    @Override
    public void notify(String message) {
        String notification = String.format("[NOTIFICATION] %s - %s",
                LocalDateTime.now(), message);
        logger.info(notification);
    }
}
