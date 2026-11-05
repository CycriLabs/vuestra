package com.cycrilabs.vuestra.notifications.core.channels.control;

import java.io.Serial;

/**
 * A notification could not be sent, e.g. because the server of the channel is unreachable.
 */
public class NotificationDeliveryException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public NotificationDeliveryException(final String message) {
        super(message);
    }

    public NotificationDeliveryException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
