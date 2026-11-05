package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.CreateNotificationDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;

class DeskBookingNotificationsTest {
    private static final UUID PERSON = UUID.randomUUID();
    private static final UUID ORGANIZATION = UUID.randomUUID();

    private static DeskBookingDTO booking() {
        final DeskBookingDTO booking = new DeskBookingDTO();
        booking.setId(UUID.randomUUID());
        booking.setOrganizationId(ORGANIZATION);
        booking.setFloorPlanName("HQ 2nd floor");
        booking.setDeskNumber("A-12");
        booking.setDate(LocalDate.of(2026, 11, 10));
        booking.setSlot(DeskBookingSlot.AFTERNOON);
        booking.setPerson(new BookingPersonDTO(PERSON, "Alice", "Doe"));
        return booking;
    }

    private static PersonDTO person(final String firstName, final String lastName,
            final String email) {
        final PersonDTO person = new PersonDTO();
        person.setId(PERSON);
        person.setFirstName(firstName);
        person.setLastName(lastName);
        person.setEmail(email);
        return person;
    }

    @Test
    void notifiesTheBookerAboutTheBooking() {
        final CreateNotificationDTO notification = DeskBookingNotifications.notification(
                NotificationType.DESK_BOOKING_CREATED, booking(),
                person("Alice", "Doe", "alice@example.com"), "Cycrilabs");

        assertThat(notification.getType()).isEqualTo(NotificationType.DESK_BOOKING_CREATED);
        assertThat(notification.getOrganizationId()).isEqualTo(ORGANIZATION);
        assertThat(notification.getRecipient().getPersonId()).isEqualTo(PERSON);
        assertThat(notification.getRecipient().getEmail()).isEqualTo("alice@example.com");
        assertThat(notification.getRecipient().getName()).isEqualTo("Alice Doe");
        assertThat(notification.getParams()).containsExactlyInAnyOrderEntriesOf(Map.of(
                "organization", "Cycrilabs",
                "floorPlan", "HQ 2nd floor",
                "desk", "A-12",
                "date", "2026-11-10",
                "slot", "AFTERNOON"));
    }

    @Test
    void addressesTheBookerByTheKnownNameParts() {
        assertThat(DeskBookingNotifications.notification(NotificationType.DESK_BOOKING_CANCELLED,
                booking(), person("Alice", null, null), "Cycrilabs").getRecipient().getName())
                .isEqualTo("Alice");
        assertThat(DeskBookingNotifications.notification(NotificationType.DESK_BOOKING_CANCELLED,
                booking(), person(" ", null, null), "Cycrilabs").getRecipient().getName())
                .isNull();
    }

    @Test
    void passesAMissingEmailOnSoTheEmailChannelSkipsTheBooker() {
        assertThat(DeskBookingNotifications.notification(NotificationType.DESK_BOOKING_CREATED,
                booking(), person("Alice", "Doe", null), "Cycrilabs").getRecipient().getEmail())
                .isNull();
    }
}
