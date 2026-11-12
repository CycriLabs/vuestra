package com.cycrilabs.vuestra.integrations.clients.alphavantage.control;

/**
 * Exception thrown when Alpha Vantage cannot be reached, rejects a request or answers with an
 * invalid response.
 */
public class AlphaVantageException extends RuntimeException {
    /**
     * Whether Alpha Vantage rejected the request because the request quota of the API key is
     * exhausted.
     */
    private final boolean rateLimited;

    AlphaVantageException(final String message, final boolean rateLimited,
            final Throwable cause) {
        super(message, cause);
        this.rateLimited = rateLimited;
    }

    public boolean isRateLimited() {
        return rateLimited;
    }
}
