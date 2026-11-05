package com.cycrilabs.vuestra.notifications.core.notifications.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationDeliveryException;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationMessage;
import com.cycrilabs.vuestra.notifications.core.channels.control.RecordingChannel;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.Notification;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.NotificationStatus;

class NotificationDeliveryTest {
    private static final Instant NOW = Instant.parse("2026-11-05T08:00:00Z");
    private static final Duration ONE_MINUTE = Duration.ofMinutes(1);
    private static final Duration ONE_HOUR = Duration.ofHours(1);

    private final RecordingChannel channel = new RecordingChannel("email");
    private final NotificationDelivery delivery = new NotificationDelivery(new TestConfig(3));

    private static Notification pending() {
        final Notification notification = new Notification();
        notification.setId(UUID.randomUUID());
        notification.setType(NotificationType.DESK_BOOKING_CANCELLED);
        notification.setChannel("email");
        notification.setRecipientPersonId(UUID.randomUUID());
        notification.setRecipientEmail("alice@example.com");
        notification.setRecipientName("Alice Doe");
        notification.setParams(Map.of("desk", "A-12"));
        notification.setNextAttemptAt(NOW);
        return notification;
    }

    @Test
    void sendsThroughTheChannel() {
        final Notification notification = pending();

        delivery.deliver(notification, Optional.of(channel), NOW);

        assertThat(channel.sent).singleElement().satisfies(message -> {
            assertThat(message.id()).isEqualTo(notification.getId());
            assertThat(message.type()).isEqualTo(NotificationType.DESK_BOOKING_CANCELLED);
            assertThat(message.recipient().getEmail()).isEqualTo("alice@example.com");
            assertThat(message.params()).containsExactly(Map.entry("desk", "A-12"));
        });
        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(notification.getAttempts()).isEqualTo(1);
        assertThat(notification.getSentAt()).isEqualTo(NOW);
        assertThat(notification.getNextAttemptAt()).isNull();
        assertThat(notification.getLastError()).isNull();
    }

    @Test
    void retriesAFailedAttemptLater() {
        channel.failure = new NotificationDeliveryException("Connection refused");
        final Notification notification = pending();

        delivery.deliver(notification, Optional.of(channel), NOW);

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(notification.getAttempts()).isEqualTo(1);
        assertThat(notification.getNextAttemptAt()).isEqualTo(NOW.plus(ONE_MINUTE));
        assertThat(notification.getLastError()).isEqualTo("Connection refused");
    }

    @Test
    void givesUpAfterTheMaximumNumberOfAttempts() {
        channel.failure = new IllegalStateException("Connection refused");
        final Notification notification = pending();
        notification.setAttempts(2);

        delivery.deliver(notification, Optional.of(channel), NOW);

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(notification.getAttempts()).isEqualTo(3);
        assertThat(notification.getNextAttemptAt()).isNull();
        assertThat(notification.getLastError()).isEqualTo("Connection refused");
    }

    @Test
    void countsAnUnavailableChannelAsFailedAttempt() {
        final Notification notification = pending();

        delivery.deliver(notification, Optional.empty(), NOW);

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(notification.getLastError()).isEqualTo("The channel email is not available");
    }

    @Test
    void doublesTheRetryDelayUpToTheMaximum() {
        assertThat(NotificationDelivery.retryDelay(1, ONE_MINUTE, ONE_HOUR)).isEqualTo(ONE_MINUTE);
        assertThat(NotificationDelivery.retryDelay(2, ONE_MINUTE, ONE_HOUR))
                .isEqualTo(Duration.ofMinutes(2));
        assertThat(NotificationDelivery.retryDelay(4, ONE_MINUTE, ONE_HOUR))
                .isEqualTo(Duration.ofMinutes(8));
        assertThat(NotificationDelivery.retryDelay(7, ONE_MINUTE, ONE_HOUR)).isEqualTo(ONE_HOUR);
        assertThat(NotificationDelivery.retryDelay(1000, ONE_MINUTE, ONE_HOUR)).isEqualTo(ONE_HOUR);
    }

    @Test
    void handsTheChannelAMessageThatAllowsMissingValues() {
        final Notification notification = pending();
        final HashMap<String, String> params = new HashMap<>();
        params.put("description", null);
        notification.setParams(params);

        final NotificationMessage message = NotificationDelivery.message(notification);

        assertThat(message.params()).containsEntry("description", null);
    }

    private record TestConfig(int maxAttempts) implements NotificationsConfig {
        @Override
        public Duration dispatchInterval() {
            return Duration.ofSeconds(10);
        }

        @Override
        public int batchSize() {
            return 20;
        }

        @Override
        public Duration retryDelay() {
            return ONE_MINUTE;
        }

        @Override
        public Duration maxRetryDelay() {
            return ONE_HOUR;
        }
    }
}
