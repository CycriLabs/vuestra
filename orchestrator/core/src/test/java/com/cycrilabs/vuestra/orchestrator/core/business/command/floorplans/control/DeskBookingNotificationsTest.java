package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.CreateNotificationDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingFrequency;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;

class DeskBookingNotificationsTest {
    private static final UUID PERSON = UUID.randomUUID();
    private static final UUID ORGANIZATION = UUID.randomUUID();
    private static final UUID ADMIN = UUID.randomUUID();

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
                "slot", "AFTERNOON",
                "type", "DESK"));
    }

    @Test
    void namesTheTypeOfTheBookedDesk() {
        final DeskBookingDTO booking = booking();
        booking.setDeskType(DeskType.PARKING_SPACE);

        assertThat(DeskBookingNotifications.notification(NotificationType.DESK_BOOKING_CREATED,
                booking, person("Alice", "Doe", "alice@example.com"), "Cycrilabs").getParams())
                .containsEntry("type", "PARKING_SPACE");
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

    @Test
    void announcesOwnBookingsAsCreated() {
        final DeskBookingDTO booking = booking();
        assertThat(DeskBookingNotifications.createdType(booking))
                .isEqualTo(NotificationType.DESK_BOOKING_CREATED);
        booking.setCreatedBy(new BookingPersonDTO(PERSON, "Alice", "Doe"));
        assertThat(DeskBookingNotifications.createdType(booking))
                .isEqualTo(NotificationType.DESK_BOOKING_CREATED);
    }

    @Test
    void announcesBookingsOnBehalfAsCreatedByOther() {
        final DeskBookingDTO booking = booking();
        booking.setCreatedBy(new BookingPersonDTO(ADMIN, "Bob", "Admin"));

        assertThat(DeskBookingNotifications.createdType(booking))
                .isEqualTo(NotificationType.DESK_BOOKING_CREATED_BY_OTHER);
    }

    @Test
    void announcesCancellationsByOthersAsCancelledByOther() {
        assertThat(DeskBookingNotifications.cancelledType(booking(), PERSON))
                .isEqualTo(NotificationType.DESK_BOOKING_CANCELLED);
        assertThat(DeskBookingNotifications.cancelledType(booking(), null))
                .isEqualTo(NotificationType.DESK_BOOKING_CANCELLED);
        assertThat(DeskBookingNotifications.cancelledType(booking(), ADMIN))
                .isEqualTo(NotificationType.DESK_BOOKING_CANCELLED_BY_OTHER);
    }

    @Test
    void announcesRemovalsUnlessTheBookerDeletedTheFloorPlan() {
        assertThat(DeskBookingNotifications.notifiesRemoval(booking(), ADMIN)).isTrue();
        assertThat(DeskBookingNotifications.notifiesRemoval(booking(), null)).isTrue();
        assertThat(DeskBookingNotifications.notifiesRemoval(booking(), PERSON)).isFalse();
    }

    @Test
    void namesThePersonWhoMadeTheChange() {
        final CreateNotificationDTO notification = DeskBookingNotifications.notification(
                NotificationType.DESK_BOOKING_CANCELLED_BY_OTHER, booking(),
                person("Alice", "Doe", "alice@example.com"), "Cycrilabs", "Bob Admin");

        assertThat(notification.getParams()).containsEntry("actor", "Bob Admin")
                .containsEntry("desk", "A-12");
    }

    @Test
    void namesTheChangeByTheBookerOrSomeoneElse() {
        assertThat(DeskBookingNotifications.changedType(booking(), PERSON))
                .isEqualTo(NotificationType.DESK_BOOKING_CHANGED);
        assertThat(DeskBookingNotifications.changedType(booking(), null))
                .isEqualTo(NotificationType.DESK_BOOKING_CHANGED);
        assertThat(DeskBookingNotifications.changedType(booking(), ADMIN))
                .isEqualTo(NotificationType.DESK_BOOKING_CHANGED_BY_OTHER);
    }

    @Test
    void describesTheBookingBeforeAChange() {
        assertThat(DeskBookingNotifications.previousParams(booking()))
                .containsExactlyInAnyOrderEntriesOf(Map.of(
                        "previousDesk", "A-12",
                        "previousFloorPlan", "HQ 2nd floor",
                        "previousDate", "2026-11-10",
                        "previousSlot", "AFTERNOON"));
    }

    @Test
    void describesASeriesWithItsRecurrence() {
        final DeskBookingSeriesDTO series = new DeskBookingSeriesDTO();
        series.setOrganizationId(ORGANIZATION);
        series.setFloorPlanName("HQ 2nd floor");
        series.setDeskNumber("A-12");
        series.setSlot(DeskBookingSlot.MORNING);
        series.setStartDate(LocalDate.of(2026, 11, 10));
        series.setEndDate(LocalDate.of(2026, 12, 15));
        series.setFrequency(DeskBookingFrequency.WEEKLY);
        series.setInterval(2);
        series.setWeekdays(EnumSet.of(DayOfWeek.THURSDAY, DayOfWeek.TUESDAY));

        assertThat(DeskBookingNotifications.seriesNotification(
                NotificationType.DESK_BOOKING_SERIES_CREATED_BY_OTHER, series,
                person("Alice", "Doe", "alice@example.com"), "Cycrilabs", "Bob Admin")
                .getParams())
                .containsExactlyInAnyOrderEntriesOf(Map.ofEntries(
                        Map.entry("organization", "Cycrilabs"),
                        Map.entry("floorPlan", "HQ 2nd floor"),
                        Map.entry("desk", "A-12"),
                        Map.entry("slot", "MORNING"),
                        Map.entry("startDate", "2026-11-10"),
                        Map.entry("endDate", "2026-12-15"),
                        Map.entry("frequency", "WEEKLY"),
                        Map.entry("interval", "2"),
                        Map.entry("weekdays", "TUESDAY,THURSDAY"),
                        Map.entry("type", "DESK"),
                        Map.entry("actor", "Bob Admin")));
    }

    @Test
    void addsTheTimeRangeAndTitleOfRoomBookings() {
        final DeskBookingDTO booking = roomBooking();

        assertThat(DeskBookingNotifications.notification(NotificationType.DESK_BOOKING_CREATED,
                booking, person("Alice", "Doe", "alice@example.com"), "Cycrilabs").getParams())
                .containsEntry("type", "MEETING_ROOM")
                .containsEntry("startTime", "09:00")
                .containsEntry("endTime", "10:30")
                .containsEntry("title", "Sprint planning");
        assertThat(DeskBookingNotifications.previousParams(booking))
                .containsEntry("previousStartTime", "09:00")
                .containsEntry("previousEndTime", "10:30");
    }

    @Test
    void invitesAttendeesWithTheBookerAsOrganizer() {
        final CreateNotificationDTO notification = DeskBookingNotifications.attendeeNotification(
                NotificationType.ROOM_BOOKING_INVITATION, roomBooking(),
                person("Carol", "Guest", "carol@example.com"), "Cycrilabs");

        assertThat(notification.getRecipient().getEmail()).isEqualTo("carol@example.com");
        assertThat(notification.getParams()).containsEntry("organizer", "Alice Doe")
                .containsEntry("title", "Sprint planning")
                .doesNotContainKey("actor");
    }

    @Test
    void informsAttendeesOnlyAboutChangesOfRoomDateTimeOrTitle() {
        final DeskBookingDTO before = roomBooking();
        final DeskBookingDTO sameMeeting = roomBooking();
        sameMeeting.setAttendees(List.of());
        final DeskBookingDTO later = roomBooking();
        later.setEndTime(LocalTime.of(11, 0));
        final DeskBookingDTO renamed = roomBooking();
        renamed.setTitle("Review");

        assertThat(DeskBookingNotifications.meetingChanged(before, sameMeeting)).isFalse();
        assertThat(DeskBookingNotifications.meetingChanged(before, later)).isTrue();
        assertThat(DeskBookingNotifications.meetingChanged(before, renamed)).isTrue();
    }

    @Test
    void readsTheAttendeesByPersonId() {
        assertThat(DeskBookingNotifications.attendees(roomBooking())).containsOnlyKeys(ADMIN);
        assertThat(DeskBookingNotifications.attendees(booking())).isEmpty();
    }

    private static DeskBookingDTO roomBooking() {
        final DeskBookingDTO booking = booking();
        booking.setDeskType(DeskType.MEETING_ROOM);
        booking.setStartTime(LocalTime.of(9, 0));
        booking.setEndTime(LocalTime.of(10, 30));
        booking.setTitle("Sprint planning");
        booking.setPerson(new BookingPersonDTO(PERSON, "Alice", "Doe"));
        booking.setAttendees(List.of(new BookingPersonDTO(ADMIN, "Bob", "Admin")));
        return booking;
    }
}
