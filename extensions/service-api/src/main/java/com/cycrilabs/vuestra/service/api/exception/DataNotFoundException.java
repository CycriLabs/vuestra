package com.cycrilabs.vuestra.service.api.exception;

import java.text.MessageFormat;

/**
 * Exception should be used if data is queried from the database but no entries were found.
 */
public class DataNotFoundException extends AbstractEntityException {
    /**
     * Create a new {@link DataNotFoundException}.
     *
     * @param message
     *         exception message
     */
    public DataNotFoundException(final String message) {
        super(message);
    }

    /**
     * Create a new {@link DataNotFoundException}.
     *
     * @param businessType
     *         business type of the object
     * @param businessIdentifier
     *         business identifier of the object
     */
    public DataNotFoundException(final String businessType, final String businessIdentifier) {
        super(MessageFormat.format("Entity of type \"{0}\" with key \"{1}\" not found",
                businessType, businessIdentifier), businessType, businessIdentifier);
    }
}
