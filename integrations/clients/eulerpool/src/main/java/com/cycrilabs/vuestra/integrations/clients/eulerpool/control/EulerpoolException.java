package com.cycrilabs.vuestra.integrations.clients.eulerpool.control;

/**
 * Exception thrown when Eulerpool cannot be reached, rejects a request or answers with an invalid
 * response.
 */
public class EulerpoolException extends RuntimeException {
    /**
     * Whether Eulerpool rejected the request because the request quota of the API key is
     * exhausted.
     */
    private final boolean rateLimited;

    EulerpoolException(final String message, final boolean rateLimited, final Throwable cause) {
        super(message, cause);
        this.rateLimited = rateLimited;
    }

    public boolean isRateLimited() {
        return rateLimited;
    }
}
