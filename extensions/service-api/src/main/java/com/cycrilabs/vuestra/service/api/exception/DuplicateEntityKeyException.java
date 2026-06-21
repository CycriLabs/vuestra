package com.cycrilabs.vuestra.service.api.exception;

import java.text.MessageFormat;

/**
 * Exception should be used if a new entity should be persisted but the provided key is already in
 * use.
 */
public class DuplicateEntityKeyException extends AbstractEntityException {
    /**
     * Create a new {@link DuplicateEntityKeyException}.
     *
     * @param message
     *         exception message
     */
    public DuplicateEntityKeyException(final String message) {
        super(message);
    }

    /**
     * Create a new {@link DuplicateEntityKeyException}.
     *
     * @param businessType
     *         business type of the object
     * @param businessIdentifier
     *         business identifier of the object
     */
    public DuplicateEntityKeyException(final String businessType, final String businessIdentifier) {
        super(MessageFormat.format("Entity of type \"{0}\" with key \"{1}\" already exists",
                businessType, businessIdentifier), businessType, businessIdentifier);
    }
}
