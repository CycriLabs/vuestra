package com.cycrilabs.vuestra.notifications.core.preferences.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.InvalidNotificationPreferenceException;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.NotificationPreferenceDTO;
import com.cycrilabs.vuestra.notifications.core.preferences.entity.NotificationPreference;

class NotificationPreferencesServiceImplTest {
    private static NotificationPreference stored(final NotificationType type,
            final String channel, final boolean enabled) {
        final NotificationPreference preference = new NotificationPreference();
        preference.setPersonId(UUID.randomUUID());
        preference.setType(type);
        preference.setChannel(channel);
        preference.setEnabled(enabled);
        return preference;
    }

    private static String describe(final NotificationPreferenceDTO preference) {
        return preference.getType() + "/" + preference.getChannel() + "=" + preference.isEnabled();
    }

    @Test
    void listsEveryTypeAndChannelEnabledUnlessStoredOtherwise() {
        final List<NotificationPreferenceDTO> result = NotificationPreferencesServiceImpl
                .preferences(List.of("chat", "email"), List.of(
                        stored(NotificationType.DESK_BOOKING_CANCELLED, "email", false),
                        stored(NotificationType.DESK_BOOKING_CREATED, "chat", true),
                        stored(NotificationType.DESK_BOOKING_CREATED, "unavailable", false)));

        assertThat(result).hasSize(NotificationType.values().length * 2);
        assertThat(result).extracting(NotificationPreferencesServiceImplTest::describe)
                .startsWith(
                        "DESK_BOOKING_CREATED/chat=true",
                        "DESK_BOOKING_CREATED/email=true",
                        "DESK_BOOKING_CANCELLED/chat=true",
                        "DESK_BOOKING_CANCELLED/email=false",
                        "DESK_BOOKING_CREATED_BY_OTHER/chat=true",
                        "DESK_BOOKING_CREATED_BY_OTHER/email=true",
                        "DESK_BOOKING_CANCELLED_BY_OTHER/chat=true",
                        "DESK_BOOKING_CANCELLED_BY_OTHER/email=true",
                        "DESK_BOOKING_REMOVED_WITH_FLOOR_PLAN/chat=true",
                        "DESK_BOOKING_REMOVED_WITH_FLOOR_PLAN/email=true");
    }

    @Test
    void listsNothingWithoutAvailableChannels() {
        assertThat(NotificationPreferencesServiceImpl.preferences(List.of(), List.of())).isEmpty();
    }

    @Test
    void acceptsPreferencesOfAvailableChannels() {
        assertThatCode(() -> NotificationPreferencesServiceImpl.validate(List.of(
                new NotificationPreferenceDTO(NotificationType.DESK_BOOKING_CREATED, "email",
                        false),
                new NotificationPreferenceDTO(NotificationType.DESK_BOOKING_CANCELLED, "email",
                        true)), Set.of("email"))).doesNotThrowAnyException();
    }

    @Test
    void rejectsAnUnavailableChannel() {
        assertThatThrownBy(() -> NotificationPreferencesServiceImpl.validate(List.of(
                new NotificationPreferenceDTO(NotificationType.DESK_BOOKING_CREATED, "sms",
                        false)), Set.of("email")))
                .isInstanceOf(InvalidNotificationPreferenceException.class)
                .hasMessage("The notification channel sms is not available");
    }

    @Test
    void rejectsAPreferenceListedTwice() {
        assertThatThrownBy(() -> NotificationPreferencesServiceImpl.validate(List.of(
                new NotificationPreferenceDTO(NotificationType.DESK_BOOKING_CREATED, "email",
                        false),
                new NotificationPreferenceDTO(NotificationType.DESK_BOOKING_CREATED, "email",
                        true)), Set.of("email")))
                .isInstanceOf(InvalidNotificationPreferenceException.class)
                .hasMessage("The preference for DESK_BOOKING_CREATED through email is listed twice");
    }
}
