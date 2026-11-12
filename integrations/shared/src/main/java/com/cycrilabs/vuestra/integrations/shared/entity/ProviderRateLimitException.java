package com.cycrilabs.vuestra.integrations.shared.entity;

/**
 * Exception thrown when a data provider rejects a request because its request quota is
 * exhausted; further requests are rejected as well until the quota is renewed.
 */
public class ProviderRateLimitException extends ProviderUnavailableException {
    public ProviderRateLimitException(final String message) {
        super(message);
    }
}
