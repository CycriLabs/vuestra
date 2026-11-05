package com.cycrilabs.vuestra.notifications.core.notifications.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.CreateNotificationDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.notifications.core.channels.control.RecordingChannel;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.Notification;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.NotificationStatus;

class NotificationsServiceImplTest {
    private static final Instant NOW = Instant.parse("2026-11-05T08:00:00Z");
    private static final UUID PERSON = UUID.randomUUID();
    private static final UUID ORGANIZATION = UUID.randomUUID();

    private final RecordingChannel email = new RecordingChannel("email");
    private final RecordingChannel chat = new RecordingChannel("chat");

    private static CreateNotificationDTO request(final String recipientEmail) {
        final CreateNotificationDTO request = new CreateNotificationDTO();
        request.setType(NotificationType.DESK_BOOKING_CREATED);
        request.setRecipient(new NotificationRecipientDTO(PERSON, recipientEmail, "Alice Doe"));
        request.setOrganizationId(ORGANIZATION);
        request.setParams(Map.of("date", "2026-11-10"));
        return request;
    }

    @Test
    void createsADueNotificationPerChannel() {
        final List<Notification> result = NotificationsServiceImpl.notifications(
                request("alice@example.com"), List.of(email, chat), Set.of(), NOW);

        assertThat(result).extracting(Notification::getChannel).containsExactly("email", "chat");
        assertThat(result).allSatisfy(notification -> {
            assertThat(notification.getType()).isEqualTo(NotificationType.DESK_BOOKING_CREATED);
            assertThat(notification.getRecipientPersonId()).isEqualTo(PERSON);
            assertThat(notification.getRecipientEmail()).isEqualTo("alice@example.com");
            assertThat(notification.getRecipientName()).isEqualTo("Alice Doe");
            assertThat(notification.getOrganizationId()).isEqualTo(ORGANIZATION);
            assertThat(notification.getParams()).containsExactly(Map.entry("date", "2026-11-10"));
            assertThat(notification.getStatus()).isEqualTo(NotificationStatus.PENDING);
            assertThat(notification.getAttempts()).isZero();
            assertThat(notification.getNextAttemptAt()).isEqualTo(NOW);
        });
    }

    @Test
    void skipsChannelsThatCannotReachTheRecipient() {
        email.needsEmail = true;

        final List<Notification> result = NotificationsServiceImpl.notifications(request(null),
                List.of(email, chat), Set.of(), NOW);

        assertThat(result).extracting(Notification::getChannel).containsExactly("chat");
    }

    @Test
    void createsNoNotificationWithoutChannels() {
        assertThat(NotificationsServiceImpl.notifications(request("alice@example.com"),
                List.of(), Set.of(), NOW)).isEmpty();
    }

    @Test
    void skipsChannelsTheRecipientOptedOutOf() {
        final List<Notification> result = NotificationsServiceImpl.notifications(
                request("alice@example.com"), List.of(email, chat), Set.of("email"), NOW);

        assertThat(result).extracting(Notification::getChannel).containsExactly("chat");
    }
}
