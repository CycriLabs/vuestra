package com.cycrilabs.vuestra.notifications.core.notifications.control;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationChannel;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationDeliveryException;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationMessage;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.Notification;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.NotificationStatus;

import io.quarkus.logging.Log;

/**
 * Sends a pending notification through its channel and records the outcome: sent, pending again
 * with an exponentially growing delay, or failed after the maximum number of attempts.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class NotificationDelivery {
    /**
     * Highest exponent of the retry delay, which keeps the doubling from overflowing.
     */
    private static final int MAX_DOUBLINGS = 20;

    private final NotificationsConfig config;

    /**
     * Sends the notification.
     *
     * @param channel the channel of the notification; empty if it is unknown or not available,
     *        which counts as failed attempt
     * @param now the time of the attempt
     */
    public void deliver(final Notification notification,
            final Optional<NotificationChannel> channel, final Instant now) {
        notification.setAttempts(notification.getAttempts() + 1);
        try {
            channel.orElseThrow(() -> new NotificationDeliveryException(
                            "The channel " + notification.getChannel() + " is not available"))
                    .send(message(notification));
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(now);
            notification.setNextAttemptAt(null);
            notification.setLastError(null);
        } catch (final RuntimeException e) {
            fail(notification, e, now);
        }
    }

    private void fail(final Notification notification, final RuntimeException error,
            final Instant now) {
        notification.setLastError(String.valueOf(error.getMessage()));
        if (notification.getAttempts() >= config.maxAttempts()) {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setNextAttemptAt(null);
            Log.errorf(error, "Gave up sending notification %s through %s after %d attempt(s)",
                    notification.getId(), notification.getChannel(),
                    Integer.valueOf(notification.getAttempts()));
        } else {
            notification.setNextAttemptAt(now.plus(retryDelay(notification.getAttempts(),
                    config.retryDelay(), config.maxRetryDelay())));
            Log.warnf(error, "Failed to send notification %s through %s, attempt %d",
                    notification.getId(), notification.getChannel(),
                    Integer.valueOf(notification.getAttempts()));
        }
    }

    /**
     * Delay after the given number of failed attempts: the base delay, doubled with each further
     * attempt, but at most the maximum delay.
     */
    static Duration retryDelay(final int attempts, final Duration base, final Duration max) {
        final int doublings = Math.min(Math.max(attempts - 1, 0), MAX_DOUBLINGS);
        final Duration delay = base.multipliedBy(1L << doublings);
        return delay.compareTo(max) > 0 ? max : delay;
    }

    static NotificationMessage message(final Notification notification) {
        return new NotificationMessage(notification.getId(), notification.getType(),
                new NotificationRecipientDTO(notification.getRecipientPersonId(),
                        notification.getRecipientEmail(), notification.getRecipientName()),
                notification.getOrganizationId(),
                Collections.unmodifiableMap(new HashMap<>(notification.getParams())),
                notification.getAttachments() == null ? List.of()
                        : List.copyOf(notification.getAttachments()));
    }
}
