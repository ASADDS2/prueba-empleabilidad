package com.company.project.domain.ports.out;

/**
 * Output port for notifications
 * Implemented by infrastructure adapters
 */
public interface NotificationPort {

    /**
     * Send a notification message
     * 
     * @param message The notification message
     */
    void notify(String message);
}
