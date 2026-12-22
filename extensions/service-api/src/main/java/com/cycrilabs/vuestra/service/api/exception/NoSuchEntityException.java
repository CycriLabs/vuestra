package com.cycrilabs.vuestra.service.api.exception;

/**
 * Unchecked counterpart of {@link DataNotFoundException} for code paths that do not declare the
 * checked exception, e.g. access checks in front of processes: the entity does not exist, or the
 * current user may not see it. Mapped to 404 Not Found.
 */
public class NoSuchEntityException extends RuntimeException {
    /**
     * Create a new {@link NoSuchEntityException}.
     *
     * @param message
     *         exception message
     */
    public NoSuchEntityException(final String message) {
        super(message);
    }
}
