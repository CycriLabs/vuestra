package com.cycrilabs.vuestra.service.api.exception;

/**
 * Exception thrown when the current user may see an entity but lacks the permission required for
 * an operation on it. Users that may not even see the entity get a {@link DataNotFoundException}
 * instead, so that its existence is not revealed. Mapped to 403 Forbidden.
 */
public class AccessDeniedException extends RuntimeException {
    /**
     * Create a new {@link AccessDeniedException}.
     *
     * @param message
     *         exception message
     */
    public AccessDeniedException(final String message) {
        super(message);
    }
}
