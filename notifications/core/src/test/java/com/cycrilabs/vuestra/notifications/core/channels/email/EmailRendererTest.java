package com.cycrilabs.vuestra.notifications.core.channels.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationDeliveryException;
import com.cycrilabs.vuestra.notifications.core.channels.control.NotificationMessage;

class EmailRendererTest {
    private final EmailRenderer renderer = new EmailRenderer(EmailTestSupport.engine());

    @ParameterizedTest
    @EnumSource(NotificationType.class)
    void rendersEveryTypeInEveryLanguage(final NotificationType type) {
        for (final Locale locale : new Locale[] { Locale.GERMAN, Locale.ENGLISH }) {
            final RenderedEmail email = renderer.render(
                    EmailTestSupport.booking(type, "Alice Doe"), locale);

            assertThat(email.subject()).isNotBlank().doesNotContain("\n");
            assertThat(email.html()).contains("A-12");
            assertThat(email.text()).contains("A-12");
        }
    }

    @Test
    void rendersABookingConfirmationInGerman() {
        final RenderedEmail email = renderer.render(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED, "Alice Doe"), Locale.GERMAN);

        assertThat(email.subject()).isEqualTo("Buchung bestätigt: Platz A-12 am 10. November 2026");
        assertThat(email.text()).startsWith("Hallo Alice Doe,")
                .contains("Datum: 10. November 2026, vormittags")
                .contains("Organisation: Cycrilabs <GmbH>");
    }

    @Test
    void rendersABookingCancellationInEnglish() {
        final RenderedEmail email = renderer.render(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CANCELLED, "Alice Doe"), Locale.ENGLISH);

        assertThat(email.subject()).isEqualTo("Booking cancelled: desk A-12 on November 10, 2026");
        assertThat(email.text()).contains("November 10, 2026, in the morning");
    }

    @Test
    void escapesTheHtmlBodyOnly() {
        final RenderedEmail email = renderer.render(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED, "Alice Doe"), Locale.GERMAN);

        assertThat(email.html()).contains("Cycrilabs &lt;GmbH&gt;").doesNotContain("<GmbH>");
        assertThat(email.text()).contains("Cycrilabs <GmbH>");
    }

    @Test
    void greetsWithoutNameIfTheNameIsUnknown() {
        final RenderedEmail email = renderer.render(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED, null), Locale.GERMAN);

        assertThat(email.text()).startsWith("Hallo,");
    }

    @Test
    void reportsAMissingParamAsDeliveryError() {
        final NotificationMessage message = EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED, "Alice Doe");
        final NotificationMessage withoutDesk = new NotificationMessage(message.id(),
                message.type(), message.recipient(), message.organizationId(),
                Map.of("date", "2026-11-10"));

        assertThatThrownBy(() -> renderer.render(withoutDesk, Locale.GERMAN))
                .isInstanceOf(NotificationDeliveryException.class)
                .hasMessageStartingWith("Cannot render the email of DESK_BOOKING_CREATED");
    }

    @Test
    void reportsAMissingLanguageAsDeliveryError() {
        assertThatThrownBy(() -> renderer.render(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED, "Alice Doe"), Locale.FRENCH))
                .isInstanceOf(NotificationDeliveryException.class)
                .hasMessage("The email template notifications/email/fr/desk-booking-created"
                        + ".subject.txt does not exist");
    }

    @Test
    void formatsDateParamsAndKeepsOthers() {
        assertThat(EmailRenderer.params(Map.of("date", "2026-11-10", "endDate", "2026-11-12",
                "desk", "2026-11-10", "startDate", "tomorrow"), Locale.GERMAN))
                .containsExactlyInAnyOrderEntriesOf(Map.of(
                        "date", "10. November 2026",
                        "endDate", "12. November 2026",
                        "desk", "2026-11-10",
                        "startDate", "tomorrow"));
    }

    @Test
    void namesThePersonWhoBookedForTheRecipient() {
        final NotificationMessage message = EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED_BY_OTHER, "Alice Doe");
        final Map<String, String> params = new HashMap<>(message.params());
        params.put("actor", "Bob Admin");
        final RenderedEmail email = renderer.render(new NotificationMessage(message.id(),
                message.type(), message.recipient(), message.organizationId(), params),
                Locale.GERMAN);

        assertThat(email.subject()).isEqualTo("Platz A-12 am 10. November 2026 für Sie gebucht");
        assertThat(email.text()).contains("Bob Admin hat den folgenden Arbeitsplatz für Sie gebucht.");
        assertThat(email.html()).contains("Bob Admin hat den folgenden Arbeitsplatz");
    }

    @Test
    void formatsDateListsAndWeekdays() {
        assertThat(EmailRenderer.params(Map.of("skippedDates", "2026-11-12, 2026-11-24",
                "weekdays", "TUESDAY,THURSDAY"), Locale.GERMAN))
                .containsExactlyInAnyOrderEntriesOf(Map.of(
                        "skippedDates", "12. November 2026, 24. November 2026",
                        "weekdays", "Dienstag, Donnerstag"));
    }

    @Test
    void describesASeriesWithItsRecurrenceAndSkippedDates() {
        final RenderedEmail email = renderer.render(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_SERIES_CREATED, "Alice Doe"), Locale.ENGLISH);

        assertThat(email.subject())
                .isEqualTo("Recurring booking confirmed: desk A-12 from November 10, 2026");
        assertThat(email.text())
                .contains("Period: November 10, 2026 until December 15, 2026\n")
                .contains("Repeats: every 2 weeks on Tuesday, Thursday\n")
                .contains("Time: in the morning\n")
                .contains("Booked: 10 dates\n")
                .contains("Not booked: November 12, 2026, November 24, 2026");
    }

    @Test
    void leavesOutSkippedDatesIfAllDatesWereBooked() {
        final NotificationMessage message = EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_SERIES_CREATED, "Alice Doe");
        final Map<String, String> params = new HashMap<>(message.params());
        params.put("skippedDates", "");
        params.put("frequency", "DAILY");
        params.put("interval", "1");
        final RenderedEmail email = renderer.render(new NotificationMessage(message.id(),
                message.type(), message.recipient(), message.organizationId(), params),
                Locale.GERMAN);

        assertThat(email.text()).contains("Wiederholung: täglich\n")
                .doesNotContain("Nicht gebucht");
        assertThat(email.html()).doesNotContain("Nicht gebucht");
    }

    @Test
    void showsAChangeBeforeAndAfter() {
        final RenderedEmail email = renderer.render(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CHANGED, "Alice Doe"), Locale.GERMAN);

        assertThat(email.subject()).isEqualTo("Buchung geändert: Platz A-12 am 10. November 2026");
        assertThat(email.text())
                .contains("Bisher: Platz B-3 (HQ 1st floor), 9. November 2026, ganztägig")
                .contains("Neu: Platz A-12 (HQ 2nd floor), 10. November 2026, vormittags");
    }

    @Test
    void explainsARemovalWithTheFloorPlan() {
        final RenderedEmail email = renderer.render(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_REMOVED_WITH_FLOOR_PLAN, "Alice Doe"),
                Locale.ENGLISH);

        assertThat(email.subject())
                .isEqualTo("Booking removed: floor plan HQ 2nd floor was deleted");
        assertThat(email.text()).contains("The floor plan HQ 2nd floor has been deleted. Your "
                + "booking of the following desk no longer exists.");
    }

    @Test
    void namesTheTypeOfAParkingSpace() {
        final RenderedEmail email = renderer.render(withParams(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CREATED, "Alice Doe"),
                Map.of("type", "PARKING_SPACE")), Locale.GERMAN);

        assertThat(email.subject())
                .isEqualTo("Buchung bestätigt: Parkplatz A-12 am 10. November 2026");
        assertThat(email.text()).contains("Ihre Buchung des folgenden Parkplatzes")
                .contains("Parkplatz: A-12");
    }

    @Test
    void keepsTheDeskWordingForDesks() {
        final RenderedEmail email = renderer.render(withParams(EmailTestSupport.deskBooking(
                NotificationType.DESK_BOOKING_CANCELLED, "Alice Doe"), Map.of("type", "DESK")),
                Locale.ENGLISH);

        assertThat(email.subject()).isEqualTo("Booking cancelled: desk A-12 on November 10, 2026");
    }

    @Test
    void showsTheTimeRangeAndTitleOfARoomBooking() {
        final RenderedEmail email = renderer.render(EmailTestSupport.roomBooking(
                NotificationType.DESK_BOOKING_CREATED, "Alice Doe"), Locale.ENGLISH);

        assertThat(email.subject()).isEqualTo("Booking confirmed: room A-12 on November 10, 2026");
        assertThat(email.text()).contains("Title: Sprint planning\nRoom: A-12\n")
                .contains("Date: November 10, 2026, from 09:00 to 10:30");
        assertThat(email.html()).contains("<td>Sprint planning</td>");
    }

    @Test
    void showsAChangedRoomBookingWithItsTimes() {
        final RenderedEmail email = renderer.render(EmailTestSupport.roomBooking(
                NotificationType.DESK_BOOKING_CHANGED, "Alice Doe"), Locale.GERMAN);

        assertThat(email.text())
                .contains("Bisher: Raum B-3 (HQ 1st floor), 9. November 2026, von 14:00 bis "
                        + "15:00 Uhr")
                .contains("Neu: Raum A-12 (HQ 2nd floor), 10. November 2026, von 09:00 bis "
                        + "10:30 Uhr")
                .contains("Titel: Sprint planning");
    }

    @Test
    void invitesAnAttendee() {
        final RenderedEmail email = renderer.render(EmailTestSupport.roomBooking(
                NotificationType.ROOM_BOOKING_INVITATION, "Alice Doe"), Locale.GERMAN);

        assertThat(email.subject()).isEqualTo("Einladung: Sprint planning am 10. November 2026");
        assertThat(email.text()).startsWith("Hallo Alice Doe,")
                .contains("Bob Admin hat Sie zu folgendem Termin eingeladen.")
                .contains("Raum: A-12\n")
                .contains("Datum: 10. November 2026, von 09:00 bis 10:30 Uhr");
    }

    @Test
    void informsAnAttendeeAboutAChangeAndACancellation() {
        final RenderedEmail changed = renderer.render(EmailTestSupport.roomBooking(
                NotificationType.ROOM_BOOKING_INVITATION_CHANGED, "Alice Doe"), Locale.ENGLISH);
        final RenderedEmail cancelled = renderer.render(EmailTestSupport.roomBooking(
                NotificationType.ROOM_BOOKING_INVITATION_CANCELLED, "Alice Doe"),
                Locale.ENGLISH);

        assertThat(changed.subject())
                .isEqualTo("Meeting changed: Sprint planning on November 10, 2026");
        assertThat(changed.text())
                .contains("Before: Room B-3 (HQ 1st floor), November 9, 2026, from 14:00 to 15:00")
                .contains("Now: Room A-12 (HQ 2nd floor), November 10, 2026, from 09:00 to 10:30");
        assertThat(cancelled.subject())
                .isEqualTo("Meeting cancelled: Sprint planning on November 10, 2026");
        assertThat(cancelled.text()).contains("Bob Admin has cancelled the following meeting");
    }

    private static NotificationMessage withParams(final NotificationMessage message,
            final Map<String, String> extra) {
        final Map<String, String> params = new HashMap<>(message.params());
        params.putAll(extra);
        return new NotificationMessage(message.id(), message.type(), message.recipient(),
                message.organizationId(), params);
    }
}
