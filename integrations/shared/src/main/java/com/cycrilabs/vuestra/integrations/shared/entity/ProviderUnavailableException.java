package com.cycrilabs.vuestra.integrations.shared.entity;

/**
 * Exception thrown when a data provider cannot be reached, rejects a request or answers with an
 * invalid response.
 */
public class ProviderUnavailableException extends RuntimeException {
    public ProviderUnavailableException(final String message) {
        super(message);
    }

    public ProviderUnavailableException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
