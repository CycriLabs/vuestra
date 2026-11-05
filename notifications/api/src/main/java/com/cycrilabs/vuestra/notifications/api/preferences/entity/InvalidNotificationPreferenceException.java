package com.cycrilabs.vuestra.notifications.api.preferences.entity;

import java.io.Serial;

/**
 * A preference names a channel that is not available or is listed twice.
 */
public class InvalidNotificationPreferenceException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidNotificationPreferenceException(final String message) {
        super(message);
    }
}
