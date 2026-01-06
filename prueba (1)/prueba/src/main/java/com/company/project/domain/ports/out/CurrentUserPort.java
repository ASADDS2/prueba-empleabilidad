package com.company.project.domain.ports.out;

import java.util.UUID;

/**
 * Output port to get the currently authenticated user
 * Implemented by infrastructure adapters (from SecurityContext)
 */
public interface CurrentUserPort {

    /**
     * Get the UUID of the currently authenticated user
     * 
     * @return The user ID
     * @throws com.company.project.domain.exception.UnauthorizedException if no user
     *                                                                    is
     *                                                                    authenticated
     */
    UUID getCurrentUserId();
}
